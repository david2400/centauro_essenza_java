package com.essenza.draco.modules.marketplace.application.services.dispute;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.domain.dto.DisputeDtos.DisputeDetailDto;
import com.essenza.draco.modules.marketplace.domain.dto.DisputeDtos.DisputeSummaryDto;
import com.essenza.draco.modules.marketplace.application.output.repository.DisputeStore;
import com.essenza.draco.modules.marketplace.application.output.repository.DisputeStore.DisputeRow;
import com.essenza.draco.modules.marketplace.application.output.repository.DisputeStore.OrderRef;
import com.essenza.draco.modules.marketplace.domain.MarketplaceRuleViolation;
import com.essenza.draco.modules.marketplace.domain.dispute.DisputeWorkflow;
import com.essenza.draco.modules.marketplace.domain.dispute.DisputeWorkflow.Reason;
import com.essenza.draco.modules.marketplace.domain.dispute.DisputeWorkflow.Status;
import com.essenza.draco.modules.marketplace.domain.plan.Money;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.exceptions.NotFoundException;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/**
 * Lógica compartida de los reclamos del comprador: apertura con plazo de respuesta (la usa el panel
 * y el reclamo del comprador desde la tienda), detalle con acciones disponibles y control de versión.
 */
@Service
public class DisputeSupport {

    final DisputeStore store;
    final ActorProvider actors;
    final Clock clock;
    final int responseDays;

    @Autowired
    public DisputeSupport(DisputeStore store, ActorProvider actors, Clock marketplaceClock,
                          @Value("${essenza.marketplace.disputes.response-days:3}") int responseDays) {
        this.store = store;
        this.actors = actors;
        this.clock = marketplaceClock;
        this.responseDays = responseDays;
    }

    /**
     * Abre el reclamo en la empresa a nombre de quien lo registra (el panel, o el comprador desde la tienda: sin token del
     * panel, lo valida quien llama). @return id del reclamo
     */
    public long openFor(long companyId, long orderId, String reasonText, String description, BigDecimal claimedAmount,
                        String actorId, String actorName) {
        OrderRef order = store.order(companyId, orderId)
                .orElseThrow(() -> new NotFoundException("No se encontró la orden " + orderId + " de un vendedor externo."));
        Reason reason = DisputeWorkflow.parse(Reason.class, reasonText, "El motivo");
        DisputeWorkflow.checkCanOpen("EXTERNAL".equals(order.sellerKind()), order.state(), store.hasOpen(order.id()), description);
        BigDecimal claimed = claimedAmount == null ? null : Money.amount(claimedAmount, "COP", "El valor reclamado");
        MarketplaceRuleViolation.check(claimed == null || claimed.compareTo(order.total()) <= 0,
                "El valor reclamado no puede superar el total de la orden.");
        Instant now = clock.instant();
        LocalDate respondBy = DisputeWorkflow.respondBy(LocalDate.now(clock), responseDays);
        long id;
        try {
            id = store.insert(companyId, order, reason.name(), clip(description, 1000), claimed, respondBy, actorId, actorName, now);
        } catch (org.springframework.dao.DataIntegrityViolationException ex) {
            throw new ConflictException("Esta orden ya tiene un reclamo abierto.");
        }
        store.setNumber(id, DisputeWorkflow.number(id));
        store.addEvent(id, "OPEN", null, Status.OPEN.name(), reason.name(), actorId, actorName, now);
        return id;
    }

    RequestActor view() {
        return actors.current().requireAny(MarketplacePermissions.DISPUTES_VIEW, MarketplacePermissions.DISPUTES_MANAGE,
                MarketplacePermissions.DISPUTES_RESOLVE);
    }

    DisputeRow load(RequestActor actor, long id, boolean forUpdate) {
        return store.find(actor.companyId(), id, forUpdate)
                .orElseThrow(() -> new NotFoundException("No se encontró el reclamo " + id + "."));
    }

    DisputeDetailDto detail(RequestActor actor, long id) {
        DisputeRow r = load(actor, id, false);
        DisputeSummaryDto s = r.summary();
        Status status = Status.valueOf(s.status());
        LocalDate today = LocalDate.now(clock);
        DisputeSummaryDto summary = new DisputeSummaryDto(s.id(), s.number(), s.orderId(), s.orderNumber(), s.purchaseId(), s.sellerId(),
                s.sellerName(), s.customerName(), s.reason(), s.status(), s.claimedAmount(), s.respondBy(),
                DisputeWorkflow.overdue(status, s.respondBy(), today), s.resolution(), s.resolutionAmount(), s.createdAt());
        List<String> actions = new ArrayList<>();
        if (!status.closed() && actor.has(MarketplacePermissions.DISPUTES_MANAGE)) {
            if (status == Status.OPEN) {
                actions.add("RESPOND");
            }
            actions.add("CANCEL");
        }
        if (!status.closed() && actor.has(MarketplacePermissions.DISPUTES_RESOLVE)
                && (status == Status.SELLER_RESPONDED || today.isAfter(s.respondBy()))) {
            actions.add("RESOLVE");
        }
        return new DisputeDetailDto(summary, r.description(), r.sellerResponse(), r.respondedAt(), r.sellerCharge(), r.resolutionNote(),
                r.devolutionId(), r.resolvedAt(), r.resolvedBy(), r.orderTotal(), r.orderState(), r.lockVersion(), r.createdByName(),
                actions, store.events(id));
    }

    static int lock(DisputeRow row, Integer requested) {
        MarketplaceRuleViolation.check(requested != null, "Falta lock_version.");
        if (requested != row.lockVersion()) {
            throw stale();
        }
        return requested;
    }

    static ConflictException stale() {
        return new ConflictException("Otra persona modificó el reclamo. Recarga para ver los cambios.");
    }

    static String clip(String value, int max) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String text = value.trim();
        return text.length() > max ? text.substring(0, max) : text;
    }
}
