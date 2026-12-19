package com.essenza.draco.modules.marketplace.application.service.plan;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.application.dto.PlanDtos.PlanEventDto;
import com.essenza.draco.modules.marketplace.application.input.plan.ListPlanEventsUseCase;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Auditoría de un plan. */
@Service
public class ListPlanEventsService implements ListPlanEventsUseCase {

    private final PlanSupport support;
    private final ActorProvider actors;

    public ListPlanEventsService(PlanSupport support, ActorProvider actors) {
        this.support = support;
        this.actors = actors;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PlanEventDto> events(long id) {
        RequestActor actor = actors.current().require(MarketplacePermissions.PLANS_VIEW);
        support.load(actor, id, false);
        return support.plans.events(actor.companyId(), id, 200);
    }
}
