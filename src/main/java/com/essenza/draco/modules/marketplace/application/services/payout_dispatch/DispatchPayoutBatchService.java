package com.essenza.draco.modules.marketplace.application.services.payout_dispatch;

import java.time.Clock;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.domain.dto.PayoutDtos.BatchDetailDto;
import com.essenza.draco.modules.marketplace.application.input.payout.GetPayoutBatchUseCase;
import com.essenza.draco.modules.marketplace.application.input.payout_dispatch.DispatchPayoutBatchUseCase;
import com.essenza.draco.modules.marketplace.application.output.payout.PayoutDispatcher.DispatchException;
import com.essenza.draco.modules.marketplace.application.output.payout.PayoutDispatcher.Dispatched;
import com.essenza.draco.modules.marketplace.application.output.repository.PayoutStore;
import com.essenza.draco.modules.marketplace.application.output.repository.PayoutStore.BatchRow;
import com.essenza.draco.modules.marketplace.domain.MarketplaceRuleViolation;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/**
 * Envía los pagos pendientes del lote al proveedor. La llamada va fuera de transacción: antes se
 * marca el lote como enviado (bloquea el pago manual) y después se guarda el resultado. Un envío
 * con resultado incierto (timeout, 5xx) se resuelve buscando el lote por referencia antes de volver
 * a enviarlo.
 */
@Service
public class DispatchPayoutBatchService implements DispatchPayoutBatchUseCase {

    private static final Logger log = LoggerFactory.getLogger(DispatchPayoutBatchService.class);

    private final PayoutDispatchSupport support;
    private final PayoutStore store;
    private final ActorProvider actors;
    private final Clock clock;
    private final GetPayoutBatchUseCase getBatch;

    public DispatchPayoutBatchService(PayoutDispatchSupport support, PayoutStore store, ActorProvider actors,
                                      Clock marketplaceClock, GetPayoutBatchUseCase getBatch) {
        this.support = support;
        this.store = store;
        this.actors = actors;
        this.clock = marketplaceClock;
        this.getBatch = getBatch;
    }

    @Override
    public BatchDetailDto dispatch(long batchId) {
        RequestActor actor = actors.current().require(MarketplacePermissions.BILLING_MANAGE);
        MarketplaceRuleViolation.check(support.dispatcher.configured(), "La dispersión automática no está configurada (llaves de "
                + support.dispatcher.provider() + " o ambiente de producción sin habilitar).");
        BatchRow current = store.batch(actor.companyId(), batchId, false).orElseThrow(() -> PayoutDispatchSupport.notFound(batchId));
        // Un envío anterior marcado como fallido pudo crear el lote: si el proveedor lo tiene, se adopta en vez de reenviar.
        if (current.dispatch() != null && "FAILED".equals(current.dispatch().status())) {
            Optional<String> existing = support.dispatcher.findByReference(current.summary().number());
            if (existing.isPresent()) {
                support.inTx(() -> store.markDispatch(batchId, support.dispatcher.provider(), "SENT", existing.get(), null,
                        "El proveedor ya tenía el lote: se retoma.", actor.userId(), clock.instant()));
                support.syncBatch(actor.companyId(), batchId);
                return getBatch.get(batchId);
            }
        }
        PayoutDispatchSupport.Prepared prepared = support.tx.execute(s -> support.prepare(actor, batchId));
        try {
            Dispatched sent = support.dispatcher.dispatch(prepared.request());
            support.inTx(() -> store.markDispatch(batchId, support.dispatcher.provider(), "SENT", sent.payoutId(), null,
                    "Enviado (" + (sent.status() == null ? "sin estado" : sent.status()) + ").", actor.userId(), clock.instant()));
            log.info("Lote de pagos {} enviado a {} ({}): {}", batchId, support.dispatcher.provider(), support.dispatcher.environment(), sent.payoutId());
        } catch (RuntimeException failure) {
            DispatchException ex = failure instanceof DispatchException d ? d
                    : new DispatchException("Error inesperado al enviar (" + failure.getClass().getSimpleName() + ").", true);
            String detail = ex.uncertain()
                    ? "Resultado incierto: " + ex.getMessage() + " Sincroniza para confirmarlo antes de cualquier otra acción."
                    : "No se pudo enviar: " + ex.getMessage();
            support.inTx(() -> store.markDispatch(batchId, support.dispatcher.provider(), ex.uncertain() ? "SENT" : "FAILED", null,
                    null, detail, actor.userId(), clock.instant()));
            log.warn("Envío del lote de pagos {} a {}: {}", batchId, support.dispatcher.provider(), detail);
        }
        return getBatch.get(batchId);
    }
}
