package com.essenza.draco.modules.marketplace.application.services.offer;

import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.domain.dto.OfferDtos.OfferDetailDto;
import com.essenza.draco.modules.marketplace.domain.dto.OfferDtos.OfferTransitionRequest;
import com.essenza.draco.modules.marketplace.application.input.offer.TransitionOfferUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.OfferStore;
import com.essenza.draco.modules.marketplace.application.output.repository.OfferStore.OfferRow;
import com.essenza.draco.modules.marketplace.domain.offer.OfferEnums.Action;
import com.essenza.draco.modules.marketplace.domain.offer.OfferEnums.Status;
import com.essenza.draco.modules.marketplace.domain.offer.OfferWorkflow;
import com.essenza.draco.modules.marketplace.domain.plan.PlanEnums;
import com.essenza.draco.shared.common.catalog.SkuPricing.SkuSnapshot;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Cambia el estado de la oferta según el flujo de moderación (con cuatro ojos opcional). */
@Service
public class TransitionOfferService implements TransitionOfferUseCase {

    private final OfferStore offers;
    private final ActorProvider actors;
    private final OfferSupport support;

    public TransitionOfferService(OfferStore offers, ActorProvider actors, OfferSupport support) {
        this.offers = offers;
        this.actors = actors;
        this.support = support;
    }

    @Override
    @Transactional
    public OfferDetailDto transition(long id, OfferTransitionRequest request) {
        RequestActor actor = actors.current();
        Action action = PlanEnums.parse(Action.class, request.action(), "La acción");
        actor.require(OfferSupport.permissionFor(action));
        OfferRow row = support.load(actor, id, true);
        OfferSupport.checkLock(row, request.lockVersion());
        SkuSnapshot sku = support.skuOrNull(row.skuId());
        OfferWorkflow.Context context = new OfferWorkflow.Context("APPROVED".equals(row.sellerStatus()),
                sku != null && sku.sellable(), actor.userId().equals(row.createdBy()), support.fourEyes());
        Status next = OfferWorkflow.transition(row.status(), action, request.reason(), context);
        String reason = request.reason() == null || request.reason().isBlank() ? null : request.reason().trim();
        Instant now = support.clock().instant();
        if (!offers.updateStatus(actor.companyId(), id, row.lockVersion(), next, reason, action == Action.APPROVE,
                sku == null ? row.catalog() : OfferSupport.copy(sku), actor.userId(), now)) {
            throw OfferSupport.stale();
        }
        offers.addEvent(actor.companyId(), id, action.name(), row.status(), next, reason, null, actor.userId(),
                actor.displayName(), now);
        return support.detail(actor, support.load(actor, id, false));
    }
}
