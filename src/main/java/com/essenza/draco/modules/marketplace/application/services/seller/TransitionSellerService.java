package com.essenza.draco.modules.marketplace.application.services.seller;

import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.domain.dto.SellerDtos.SellerDetailDto;
import com.essenza.draco.modules.marketplace.domain.dto.SellerDtos.SellerTransitionRequest;
import com.essenza.draco.modules.marketplace.application.input.seller.TransitionSellerUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerStore;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerStore.SellerRow;
import com.essenza.draco.modules.marketplace.domain.plan.PlanEnums;
import com.essenza.draco.modules.marketplace.domain.seller.SellerEnums.Action;
import com.essenza.draco.modules.marketplace.domain.seller.SellerEnums.Status;
import com.essenza.draco.modules.marketplace.domain.seller.SellerWorkflow;
import com.essenza.draco.modules.marketplace.domain.seller.SellerWorkflow.Readiness;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Cambia el estado del vendedor según el flujo, con motivo y auditoría. */
@Service
public class TransitionSellerService implements TransitionSellerUseCase {

    private final SellerStore sellers;
    private final ActorProvider actors;
    private final SellerSupport support;

    public TransitionSellerService(SellerStore sellers, ActorProvider actors, SellerSupport support) {
        this.sellers = sellers;
        this.actors = actors;
        this.support = support;
    }

    @Override
    @Transactional
    public SellerDetailDto transition(long id, SellerTransitionRequest request) {
        RequestActor actor = actors.current();
        Action action = PlanEnums.parse(Action.class, request.action(), "La acción");
        actor.require(SellerSupport.permissionFor(action));
        SellerRow row = support.load(actor, id, true);
        SellerSupport.checkVersion(row, request.version());
        Readiness readiness = support.readiness(actor, row);
        Status next = SellerWorkflow.transition(row.status(), action, request.reason(), readiness);
        Instant now = support.clock().instant();
        String reason = request.reason() == null || request.reason().isBlank() ? null : request.reason().trim();
        if (!sellers.updateStatus(actor.companyId(), id, row.version(), next, reason, action == Action.APPROVE,
                actor.userId(), now)) {
            throw SellerSupport.stale();
        }
        sellers.addEvent(actor.companyId(), id, action.name(), row.status(), next, reason, null, actor.userId(),
                actor.displayName(), now);
        return support.detail(actor, support.load(actor, id, false));
    }
}
