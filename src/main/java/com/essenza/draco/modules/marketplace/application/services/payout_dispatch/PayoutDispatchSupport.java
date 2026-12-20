package com.essenza.draco.modules.marketplace.application.services.payout_dispatch;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionOperations;
import org.springframework.transaction.support.TransactionTemplate;

import com.essenza.draco.modules.marketplace.application.input.payout.ListPayoutDispatchProblemsUseCase;
import com.essenza.draco.modules.marketplace.application.output.payout.PayoutDispatcher;
import com.essenza.draco.modules.marketplace.application.output.payout.PayoutDispatcher.DispatchItem;
import com.essenza.draco.modules.marketplace.application.output.payout.PayoutDispatcher.DispatchRequest;
import com.essenza.draco.modules.marketplace.application.output.payout.PayoutDispatcher.TxStatus;
import com.essenza.draco.modules.marketplace.application.output.repository.PayoutStore;
import com.essenza.draco.modules.marketplace.application.output.repository.PayoutStore.BatchRow;
import com.essenza.draco.modules.marketplace.application.output.repository.PayoutStore.DispatchRow;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerLedgerStore;
import com.essenza.draco.modules.marketplace.domain.MarketplaceRuleViolation;
import com.essenza.draco.modules.marketplace.domain.payout.PayoutDispatchRules;
import com.essenza.draco.modules.marketplace.domain.payout.PayoutRules;
import com.essenza.draco.modules.marketplace.domain.payout.PayoutRules.BatchStatus;
import com.essenza.draco.modules.marketplace.domain.payout.PayoutRules.ItemStatus;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.exceptions.NotFoundException;
import com.essenza.draco.shared.security.RequestActor;

/**
 * Maquinaria compartida de la dispersión automática: preparación del envío (marca el lote como
 * enviado antes de llamar al proveedor, lo que bloquea el pago manual) y aplicación del resultado
 * (asienta SETTLEMENT por cada pago aprobado y deja rechazados los fallidos). La llamada al
 * proveedor va siempre fuera de transacción.
 */
@Service
public class PayoutDispatchSupport {

    static final String SYSTEM_ID = "system:payouts";
    /** Sin rastro del lote en el proveedor tras este tiempo, el envío se da por fallido. */
    static final Duration LOST_AFTER = Duration.ofMinutes(30);

    final PayoutStore store;
    final SellerLedgerStore ledger;
    final PayoutDispatcher dispatcher;
    final Clock clock;
    final TransactionOperations tx;
    final ListPayoutDispatchProblemsUseCase dispatchProblems;

    @Autowired
    public PayoutDispatchSupport(PayoutStore store, SellerLedgerStore ledger, PayoutDispatcher dispatcher,
                                 Clock marketplaceClock, PlatformTransactionManager transactions,
                                 ListPayoutDispatchProblemsUseCase dispatchProblems) {
        this(store, ledger, dispatcher, marketplaceClock, new TransactionTemplate(transactions), dispatchProblems);
    }

    /** Constructor crudo para las pruebas de integración. */
    public PayoutDispatchSupport(PayoutStore store, SellerLedgerStore ledger, PayoutDispatcher dispatcher,
                                 Clock marketplaceClock, TransactionOperations tx,
                                 ListPayoutDispatchProblemsUseCase dispatchProblems) {
        this.store = store;
        this.ledger = ledger;
        this.dispatcher = dispatcher;
        this.clock = marketplaceClock;
        this.tx = tx;
        this.dispatchProblems = dispatchProblems;
    }

    record Prepared(DispatchRequest request, String idempotencyKey) {
    }

    Prepared prepare(RequestActor actor, long batchId) {
        BatchRow batch = store.batch(actor.companyId(), batchId, true).orElseThrow(() -> notFound(batchId));
        MarketplaceRuleViolation.check(BatchStatus.OPEN.name().equals(batch.summary().status()),
                "El lote " + batch.summary().number() + " ya está cerrado o anulado.");
        String previous = batch.dispatch() == null ? null : batch.dispatch().status();
        if ("SENT".equals(previous) || "DONE".equals(previous)) {
            throw new ConflictException("El lote " + batch.summary().number() + " ya se envió a dispersión.");
        }
        List<DispatchRow> rows = store.dispatchRows(batchId).stream().filter(r -> ItemStatus.PENDING.name().equals(r.status())).toList();
        MarketplaceRuleViolation.check(!rows.isEmpty(), "El lote no tiene pagos pendientes.");
        List<String> problems = dispatchProblems.dispatchProblems(batchId);
        MarketplaceRuleViolation.check(problems.isEmpty(), "Faltan datos para la dispersión: " + String.join("; ", problems) + ".");
        // Igual que el pago manual: nunca se envía más de lo que la tienda le debe hoy a cada vendedor.
        Map<Long, BigDecimal> balances = ledger.balances(actor.companyId());
        List<DispatchItem> items = new ArrayList<>();
        for (DispatchRow row : rows) {
            BigDecimal owed = PayoutRules.owed(balances.get(row.sellerId()));
            if (row.amount().compareTo(owed) > 0) {
                throw new ConflictException("Al vendedor " + row.sellerId() + " hoy se le deben " + owed.toPlainString()
                        + ", menos que su pago en el lote (" + row.amount().toPlainString() + "). Recházalo antes de enviar.");
            }
            String reference = PayoutDispatchRules.reference(batch.summary().number(), row.itemId());
            store.setItemProvider(row.itemId(), reference, null, null, null);
            boolean key = "BRE_B_KEY".equals(row.accountType());
            items.add(new DispatchItem(reference, PayoutDispatchRules.cents(row.amount()), row.holderName(), row.email(),
                    row.holderDocType(), row.holderDocNumber(), key ? row.accountNumber() : null, key ? null : row.providerBankId(),
                    key ? null : PayoutDispatchRules.accountType(row.accountType()), key ? null : row.accountNumber()));
        }
        // Tras un fallo definitivo (el proveedor no creó nada) va una llave nueva: la anterior devolvería el mismo error 24 h.
        String key = PayoutDispatchRules.idempotencyKey(batch.summary().number(), batchId);
        if ("FAILED".equals(previous)) {
            key = clip(key, 52) + "-R" + (clock.instant().getEpochSecond() % 10_000_000_000L);
        }
        store.markDispatch(batchId, dispatcher.provider(), "SENT", null, key, "Enviando…", actor.userId(), clock.instant());
        return new Prepared(new DispatchRequest(batch.summary().number(), key, items), key);
    }

    /** @return true si el lote quedó con todos sus pagos resueltos */
    boolean syncBatch(long companyId, long batchId) {
        BatchRow batch = store.batch(companyId, batchId, false).orElseThrow(() -> notFound(batchId));
        if (batch.dispatch() == null || !"SENT".equals(batch.dispatch().status())) {
            return false;
        }
        String payoutId = batch.dispatch().providerBatchId();
        if (payoutId == null) {
            Optional<String> found = dispatcher.findByReference(batch.summary().number());
            if (found.isEmpty()) {
                Instant sentAt = batch.dispatch().dispatchedAt();
                if (sentAt != null && sentAt.plus(LOST_AFTER).isBefore(clock.instant())) {
                    inTx(() -> store.markDispatch(batchId, dispatcher.provider(), "FAILED", null, null,
                            "El proveedor no registra el lote: puedes volver a enviarlo.", SYSTEM_ID, clock.instant()));
                }
                return false;
            }
            payoutId = found.get();
            String id = payoutId;
            inTx(() -> store.markDispatch(batchId, dispatcher.provider(), "SENT", id, null,
                    "Lote confirmado en el proveedor.", SYSTEM_ID, clock.instant()));
        }
        List<TxStatus> statuses = dispatcher.transactions(payoutId);
        String providerBatchId = payoutId;
        Boolean finished = tx.execute(s -> apply(companyId, batchId, providerBatchId, statuses));
        return Boolean.TRUE.equals(finished);
    }

    private boolean apply(long companyId, long batchId, String providerBatchId, List<TxStatus> statuses) {
        BatchRow batch = store.batch(companyId, batchId, true).orElseThrow(() -> notFound(batchId));
        if (batch.dispatch() == null || !"SENT".equals(batch.dispatch().status())) {
            return false;
        }
        Map<String, TxStatus> byReference = new HashMap<>();
        statuses.forEach(t -> {
            if (t.reference() != null) {
                byReference.put(t.reference(), t);
            }
        });
        Instant now = clock.instant();
        LocalDate today = LocalDate.now(clock);
        String actorName = dispatcher.provider();
        for (DispatchRow row : store.dispatchRows(batchId)) {
            if (!ItemStatus.PENDING.name().equals(row.status()) || row.providerReference() == null) {
                continue;
            }
            TxStatus status = byReference.get(row.providerReference());
            if (status == null) {
                continue;
            }
            store.setItemProvider(row.itemId(), null, status.id(), status.status(), status.detail());
            PayoutDispatchRules.Outcome outcome = PayoutDispatchRules.outcome(status.status());
            if (outcome == PayoutDispatchRules.Outcome.PAID) {
                // El dinero ya salió: se asienta lo pagado aunque el saldo haya cambiado (lo ajusta el estado de cuenta).
                String reference = clip(status.id() == null ? providerBatchId : status.id(), 60);
                ledger.post(companyId, new SellerLedgerStore.NewEntry(row.sellerId(), "SETTLEMENT", row.amount(), "COP", today, null,
                        BigDecimal.ZERO, clip(batch.summary().number() + " · " + actorName + " " + reference, 80), null, null,
                        "PAYOUT:" + row.itemId(), "Dispersión automática"), SYSTEM_ID, actorName, now);
                store.settleItem(row.itemId(), ItemStatus.PAID.name(), reference, today, "Dispersión automática", SYSTEM_ID, actorName, now);
            } else if (outcome == PayoutDispatchRules.Outcome.FAILED) {
                store.settleItem(row.itemId(), ItemStatus.REJECTED.name(), null, null,
                        clip("Rechazado por " + actorName + (status.detail() == null ? "" : ": " + status.detail()), 500), SYSTEM_ID,
                        actorName, now);
            }
        }
        List<DispatchRow> after = store.dispatchRows(batchId);
        int pending = (int) after.stream().filter(r -> ItemStatus.PENDING.name().equals(r.status())).count();
        int paid = (int) after.stream().filter(r -> ItemStatus.PAID.name().equals(r.status())).count();
        if (pending == 0) {
            store.markDispatch(batchId, dispatcher.provider(), "DONE", null, null, "Todos los pagos con resultado.", SYSTEM_ID, now);
            BatchStatus status = PayoutRules.statusOf(pending, paid);
            store.setBatchStatus(batchId, status.name(), null, status == BatchStatus.OPEN ? null : now);
            return true;
        }
        return false;
    }

    void inTx(Runnable work) {
        tx.execute(s -> {
            work.run();
            return null;
        });
    }

    static String normalize(String name) {
        String plain = Normalizer.normalize(name, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toUpperCase(Locale.ROOT);
        return plain.replaceAll("\\b(S\\.?A\\.?S?|BANCO|BANK|COLOMBIA)\\b", " ").replaceAll("[^A-Z0-9]+", "");
    }

    static NotFoundException notFound(long id) {
        return new NotFoundException("Lote de pagos no encontrado: " + id);
    }

    static String clip(String value, int max) {
        return value == null || value.length() <= max ? value : value.substring(0, max);
    }
}
