package com.essenza.draco.modules.marketplace.application.service.plan;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.application.dto.PlanDtos.PlanDto;
import com.essenza.draco.modules.marketplace.application.input.plan.GetPlanUseCase;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Detalle de un plan. */
@Service
public class GetPlanService implements GetPlanUseCase {

    private final PlanSupport support;
    private final ActorProvider actors;

    public GetPlanService(PlanSupport support, ActorProvider actors) {
        this.support = support;
        this.actors = actors;
    }

    @Override
    @Transactional(readOnly = true)
    public PlanDto get(long id) {
        RequestActor actor = actors.current().requireAny(MarketplacePermissions.PLANS_VIEW, MarketplacePermissions.PLANS_ASSIGN);
        return support.detail(actor, id);
    }
}
