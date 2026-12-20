package com.essenza.draco.modules.marketplace.application.services.payout;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.domain.dto.PayoutDtos.BankAccountDto;
import com.essenza.draco.modules.marketplace.domain.dto.PayoutDtos.BatchDetailDto;
import com.essenza.draco.modules.marketplace.domain.dto.PayoutDtos.DispatchDto;
import com.essenza.draco.modules.marketplace.domain.dto.PayoutDtos.ItemDto;
import com.essenza.draco.modules.marketplace.domain.dto.PayoutDtos.PayRequest;
import com.essenza.draco.modules.marketplace.domain.dto.PayoutDtos.PayeeDto;
import com.essenza.draco.modules.marketplace.domain.dto.PayoutDtos.ReasonRequest;
import com.essenza.draco.modules.marketplace.application.output.payout.PayoutDispatcher;
import com.essenza.draco.modules.marketplace.application.output.repository.PayoutStore;
import com.essenza.draco.modules.marketplace.application.output.repository.PayoutStore.BatchRow;
import com.essenza.draco.modules.marketplace.application.output.repository.PayoutStore.SellerRef;
import com.essenza.draco.modules.marketplace.application.output.repository.PayoutStore.Stored;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerLedgerStore;
import com.essenza.draco.modules.marketplace.domain.MarketplaceRuleViolation;
import com.essenza.draco.modules.marketplace.domain.payout.PayoutDispatchRules;
import com.essenza.draco.modules.marketplace.domain.payout.PayoutRules;
import com.essenza.draco.modules.marketplace.domain.payout.PayoutRules.BankAccount;
import com.essenza.draco.modules.marketplace.domain.payout.PayoutRules.BatchStatus;
import com.essenza.draco.modules.marketplace.domain.payout.PayoutRules.ItemStatus;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.exceptions.NotFoundException;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/**
 * Lógica compartida de los lotes de pagos a vendedores: saldos liberados/retenidos, liquidación de
 * un pago (asienta SETTLEMENT, clave PAYOUT:{pago}), estado del lote y armado del detalle con las
 * acciones disponibles y la cuenta enmascarada según el permiso.
 */
@Service
public class PayoutSupport {

    final PayoutStore store;
    final SellerLedgerStore ledger;
    final ActorProvider actors;
    final Clock clock;
    final int holdDays;
    final PayoutDispatcher dispatcher;

    @Autowired
    public PayoutSupport(PayoutStore store, SellerLedgerStore ledger, ActorProvider actors, Clock marketplaceClock,
                         @Value("${essenza.marketplace.payouts.hold-days:7}") int holdDays, PayoutDispatcher dispatcher) {
        this(store, ledger, actors, marketplaceClock, Math.max(0, Math.min(holdDays, 90)), dispatcher, true);
    }

    /** Constructor crudo para las pruebas de integración. */
    public PayoutSupport(PayoutStore store, SellerLedgerStore ledger, ActorProvider actors, Clock marketplaceClock,
                         int holdDays, PayoutDispatcher dispatcher, boolean clamped) {
        this.store = store;
        this.ledger = ledger;
        this.actors = actors;
        this.clock = marketplaceClock;
        this.holdDays = holdDays;
        this.dispatcher = dispatcher;
    }

    /** Hasta qué día (inclusive) se liberan las órdenes entregadas. */
    public LocalDate releasedThrough() {
        return LocalDate.now(clock).minusDays(holdDays + 1L);
    }

    List<PayeeDto> payees(long companyId, boolean full) {
        Map<Long, BigDecimal> balances = ledger.balances(companyId);
        Map<Long, BigDecimal> held = store.held(companyId, releasedThrough().plusDays(1).atStartOfDay());
        Map<Long, Stored> accounts = store.bankAccounts(companyId);
        Map<Long, PayoutStore.PendingRef> pending = store.pendingBySeller(companyId);
        List<PayeeDto> result = new ArrayList<>();
        for (SellerRef seller : store.sellers(companyId).values()) {
            BigDecimal owed = PayoutRules.owed(balances.get(seller.id()));
            if (owed.signum() <= 0) {
                continue;
            }
            BigDecimal retained = held.getOrDefault(seller.id(), BigDecimal.ZERO).max(BigDecimal.ZERO).min(owed);
            PayoutStore.PendingRef open = pending.get(seller.id());
            result.add(new PayeeDto(seller.id(), seller.name(), seller.doc(), owed, retained,
                    PayoutRules.payable(balances.get(seller.id()), retained), dto(accounts.get(seller.id()), full),
                    open == null ? null : open.batchId(), open == null ? null : open.number()));
        }
        return result;
    }

    void settle(RequestActor actor, BatchRow batch, ItemDto item, PayRequest request) {
        MarketplaceRuleViolation.check(ItemStatus.PENDING.name().equals(item.status()),
                "El pago a " + item.sellerName() + " ya no está pendiente.");
        String reference = clip(request == null ? null : request.reference(), 60);
        MarketplaceRuleViolation.check(reference != null, "Indica la referencia de la transferencia.");
        LocalDate today = LocalDate.now(clock);
        LocalDate paidOn = request.paidOn() == null ? today : request.paidOn();
        MarketplaceRuleViolation.check(!paidOn.isAfter(today), "La fecha del pago no puede ser futura.");
        // El saldo pudo cambiar desde que se armó el lote (cancelaciones, reembolsos): nunca se liquida más de lo debido.
        BigDecimal owed = PayoutRules.owed(ledger.balances(actor.companyId()).get(item.sellerId()));
        if (item.amount().compareTo(owed) > 0) {
            throw new ConflictException("A " + item.sellerName() + " hoy se le deben " + owed.toPlainString()
                    + ", menos que el pago del lote (" + item.amount().toPlainString() + "). Recházalo y arma uno nuevo.");
        }
        Instant now = clock.instant();
        String ledgerReference = clip(batch.summary().number() + " · " + reference, 80);
        boolean posted = ledger.post(actor.companyId(), new SellerLedgerStore.NewEntry(item.sellerId(), "SETTLEMENT", item.amount(),
                item.currency(), paidOn, null, BigDecimal.ZERO, ledgerReference, null, null, "PAYOUT:" + item.id(),
                clip(request.note(), 500)), actor.userId(), actor.displayName(), now);
        if (!posted || !store.settleItem(item.id(), ItemStatus.PAID.name(), reference, paidOn, clip(request.note(), 500), actor.userId(),
                actor.displayName(), now)) {
            throw new ConflictException("El pago a " + item.sellerName() + " ya estaba registrado.");
        }
    }

    void refresh(long batchId, String reason) {
        List<ItemDto> items = store.items(batchId);
        int pending = (int) items.stream().filter(i -> ItemStatus.PENDING.name().equals(i.status())).count();
        int paid = (int) items.stream().filter(i -> ItemStatus.PAID.name().equals(i.status())).count();
        BatchStatus status = PayoutRules.statusOf(pending, paid);
        store.setBatchStatus(batchId, status.name(), reason, status == BatchStatus.OPEN ? null : clock.instant());
    }

    BatchRow openBatch(RequestActor actor, long batchId) {
        BatchRow batch = store.batch(actor.companyId(), batchId, true).orElseThrow(() -> notFound(batchId));
        MarketplaceRuleViolation.check(BatchStatus.OPEN.name().equals(batch.summary().status()),
                "El lote " + batch.summary().number() + " ya está cerrado o anulado.");
        if (batch.dispatch() != null && "SENT".equals(batch.dispatch().status())) {
            throw new ConflictException("El lote " + batch.summary().number()
                    + " está en dispersión automática: el resultado de cada pago llega del proveedor (usa Sincronizar).");
        }
        return batch;
    }

    public BatchDetailDto detail(RequestActor actor, long batchId) {
        BatchRow batch = store.batch(actor.companyId(), batchId, false).orElseThrow(() -> notFound(batchId));
        boolean manage = actor.has(MarketplacePermissions.BILLING_MANAGE);
        List<ItemDto> items = store.items(batchId).stream().map(i -> manage ? i : masked(i)).toList();
        List<String> actions = new ArrayList<>();
        PayoutStore.DispatchState state = batch.dispatch();
        String dispatchStatus = state == null ? null : state.status();
        boolean open = BatchStatus.OPEN.name().equals(batch.summary().status());
        boolean inProvider = "SENT".equals(dispatchStatus);
        List<String> problems = List.of();
        if (manage) {
            if (open && !inProvider) {
                actions.add("PAY");
                actions.add("REJECT");
                if (batch.summary().paid() == 0) {
                    actions.add("CANCEL");
                }
            }
            actions.add("EXPORT");
            if (dispatcher != null && open && batch.summary().pending() > 0 && !inProvider) {
                problems = problems(batchId);
                if (dispatcher.configured() && problems.isEmpty()) {
                    actions.add("DISPATCH");
                }
            }
            if (dispatcher != null && inProvider) {
                actions.add("SYNC");
            }
        }
        DispatchDto dispatch = dispatcher == null ? null : new DispatchDto(dispatcher.provider(), dispatcher.environment(),
                dispatcher.configured(), dispatchStatus, state == null ? null : state.providerBatchId(),
                state == null ? null : state.detail(), state == null ? null : state.dispatchedAt(), problems);
        return new BatchDetailDto(batch.summary(), batch.holdDays(), batch.note(), batch.statusReason(), items, actions, dispatch);
    }

    /** Qué le falta a cada pago pendiente del lote para la dispersión automática. */
    List<String> problems(long batchId) {
        List<String> result = new ArrayList<>();
        Map<Long, String> names = new java.util.HashMap<>();
        store.items(batchId).forEach(i -> names.put(i.id(), i.sellerName()));
        for (PayoutStore.DispatchRow row : store.dispatchRows(batchId)) {
            if (!ItemStatus.PENDING.name().equals(row.status())) {
                continue;
            }
            List<String> missing = PayoutDispatchRules.problems(row.accountType(), row.accountNumber(), row.providerBankId(), row.email(),
                    row.holderName(), row.holderDocType());
            if (!missing.isEmpty()) {
                result.add(names.getOrDefault(row.itemId(), "#" + row.itemId()) + ": " + String.join(", ", missing));
            }
        }
        return result;
    }

    static ItemDto masked(ItemDto i) {
        return new ItemDto(i.id(), i.sellerId(), i.sellerName(), i.sellerDoc(), i.amount(), i.currency(), i.bankName(), i.bankCode(),
                i.accountType(), i.keyType(), PayoutRules.mask(i.accountNumber()), i.holderName(), i.holderDocType(), i.holderDocNumber(), i.status(), i.reference(),
                i.paidOn(), i.note(), i.actorName(), i.updatedAt(), i.providerStatus(), i.providerDetail());
    }

    static BankAccountDto dto(Stored stored, boolean full) {
        if (stored == null) {
            return null;
        }
        BankAccount a = stored.account();
        return new BankAccountDto(a.bankId(), a.bankCode(), a.bankName(), a.accountType(), a.keyType(),
                full ? a.accountNumber() : PayoutRules.mask(a.accountNumber()), a.holderName(), a.holderDocType(), a.holderDocNumber(),
                !full, stored.updatedByName(), stored.updatedAt());
    }

    void requireSeller(RequestActor actor, long sellerId) {
        if (!store.sellers(actor.companyId()).containsKey(sellerId)) {
            throw new NotFoundException("No se encontró el vendedor externo " + sellerId + ".");
        }
    }

    RequestActor view() {
        return actors.current().requireAny(MarketplacePermissions.BILLING_VIEW, MarketplacePermissions.BILLING_MANAGE);
    }

    static String reason(ReasonRequest request) {
        String reason = clip(request == null ? null : request.reason(), 500);
        MarketplaceRuleViolation.check(reason != null && reason.length() >= 5, "Explica el motivo (mínimo 5 caracteres).");
        return reason;
    }

    static NotFoundException notFound(long id) {
        return new NotFoundException("Lote de pagos no encontrado: " + id);
    }

    static String clip(String value, int max) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String v = value.trim();
        return v.length() <= max ? v : v.substring(0, max);
    }
}
