package com.essenza.draco.modules.marketplace.application.services.plan;

import java.time.Clock;
import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.domain.dto.PlanDtos.PlanDto;
import com.essenza.draco.modules.marketplace.domain.dto.PlanDtos.SavePlanRequest;
import com.essenza.draco.modules.marketplace.application.input.plan.UpdatePlanUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.PlanStore.PlanRow;
import com.essenza.draco.modules.marketplace.application.services.TermsMapper;
import com.essenza.draco.modules.marketplace.domain.MarketplaceRuleViolation;
import com.essenza.draco.modules.marketplace.domain.plan.CommercialPlan;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Edita un plan en borrador (el código no se cambia). */
@Service
public class UpdatePlanService implements UpdatePlanUseCase {

    private final PlanSupport support;
    private final ActorProvider actors;
    private final Clock clock;

    public UpdatePlanService(PlanSupport support, ActorProvider actors, Clock marketplaceClock) {
        this.support = support;
        this.actors = actors;
        this.clock = marketplaceClock;
    }

    @Override
    @Transactional
    public PlanDto update(long id, SavePlanRequest request) {
        RequestActor actor = actors.current().require(MarketplacePermissions.PLANS_MANAGE);
        PlanRow row = support.load(actor, id, true);
        PlanSupport.checkLock(row, request.lockVersion());
        if (request.code() != null && !request.code().isBlank()
                && !CommercialPlan.normalizeCode(request.code()).equals(row.plan().code())) {
            throw new MarketplaceRuleViolation("El código de un plan no se cambia; crea otro plan.");
        }
        CommercialPlan edited = row.plan().edit(request.name(), request.description(), TermsMapper.fromRequest(request),
                request.validFrom() == null ? row.plan().validFrom() : request.validFrom(), request.validTo());
        Instant now = clock.instant();
        if (!support.plans.updateDraft(actor.companyId(), id, row.lockVersion(), edited, actor.userId(), now)) {
            throw PlanSupport.stale();
        }
        support.plans.addEvent(actor.companyId(), id, "EDITED", null, actor.userId(), actor.displayName(), now);
        return support.detail(actor, id);
    }
}
