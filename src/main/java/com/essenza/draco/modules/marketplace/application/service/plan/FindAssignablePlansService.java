package com.essenza.draco.modules.marketplace.application.service.plan;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.application.dto.PlanDtos.PlanDto;
import com.essenza.draco.modules.marketplace.application.input.plan.FindAssignablePlansUseCase;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Planes publicados que se pueden asignar hoy (buscador del formulario de asignación). */
@Service
public class FindAssignablePlansService implements FindAssignablePlansUseCase {

    private final PlanSupport support;
    private final ActorProvider actors;

    public FindAssignablePlansService(PlanSupport support, ActorProvider actors) {
        this.support = support;
        this.actors = actors;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PlanDto> assignable(String q) {
        RequestActor actor = actors.current().require(MarketplacePermissions.PLANS_ASSIGN);
        return support.plans.assignable(actor.companyId(), q, support.today(), 20).stream().map(r -> PlanSupport.toDto(r, 0)).toList();
    }
}
