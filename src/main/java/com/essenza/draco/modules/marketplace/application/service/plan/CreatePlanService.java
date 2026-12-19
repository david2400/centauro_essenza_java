package com.essenza.draco.modules.marketplace.application.service.plan;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.application.dto.PlanDtos.PlanDto;
import com.essenza.draco.modules.marketplace.application.dto.PlanDtos.SavePlanRequest;
import com.essenza.draco.modules.marketplace.application.input.plan.CreatePlanUseCase;
import com.essenza.draco.modules.marketplace.application.service.TermsMapper;
import com.essenza.draco.modules.marketplace.domain.plan.CommercialPlan;
import com.essenza.draco.modules.marketplace.domain.plan.PlanTerms;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Crea un plan en borrador. */
@Service
public class CreatePlanService implements CreatePlanUseCase {

    private final PlanSupport support;
    private final ActorProvider actors;
    private final Clock clock;

    public CreatePlanService(PlanSupport support, ActorProvider actors, Clock marketplaceClock) {
        this.support = support;
        this.actors = actors;
        this.clock = marketplaceClock;
    }

    @Override
    @Transactional
    public PlanDto create(SavePlanRequest request) {
        RequestActor actor = actors.current().require(MarketplacePermissions.PLANS_MANAGE);
        PlanTerms terms = TermsMapper.fromRequest(request);
        LocalDate from = request.validFrom() == null ? support.today() : request.validFrom();
        CommercialPlan draft = CommercialPlan.draft(request.code(), request.name(), request.description(), terms, from,
                request.validTo());
        if (support.plans.maxVersion(actor.companyId(), draft.code()) > 0) {
            throw new ConflictException("Ya existe un plan con el código " + draft.code()
                    + ". Para cambiar sus condiciones crea una nueva versión.");
        }
        Instant now = clock.instant();
        long id = support.plans.insert(actor.companyId(), draft, actor.userId(), now);
        support.plans.addEvent(actor.companyId(), id, "CREATED", draft.code() + " v1", actor.userId(), actor.displayName(), now);
        return support.detail(actor, id);
    }
}
