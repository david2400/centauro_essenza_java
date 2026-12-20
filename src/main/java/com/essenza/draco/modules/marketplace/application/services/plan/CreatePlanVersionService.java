package com.essenza.draco.modules.marketplace.application.services.plan;

import java.time.Clock;
import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.domain.dto.PlanDtos.PlanDto;
import com.essenza.draco.modules.marketplace.application.input.plan.CreatePlanVersionUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.PlanStore.PlanRow;
import com.essenza.draco.modules.marketplace.domain.plan.CommercialPlan;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Borrador de la siguiente versión, copiando las condiciones de esta. */
@Service
public class CreatePlanVersionService implements CreatePlanVersionUseCase {

    private final PlanSupport support;
    private final ActorProvider actors;
    private final Clock clock;

    public CreatePlanVersionService(PlanSupport support, ActorProvider actors, Clock marketplaceClock) {
        this.support = support;
        this.actors = actors;
        this.clock = marketplaceClock;
    }

    @Override
    @Transactional
    public PlanDto newVersion(long id, Integer lockVersion) {
        RequestActor actor = actors.current().require(MarketplacePermissions.PLANS_MANAGE);
        PlanRow row = support.load(actor, id, true);
        PlanSupport.checkLock(row, lockVersion);
        int next = support.plans.maxVersion(actor.companyId(), row.plan().code()) + 1;
        CommercialPlan draft = row.plan().nextVersionDraft(next, support.today());
        Instant now = clock.instant();
        long newId = support.plans.insert(actor.companyId(), draft, actor.userId(), now);
        support.plans.addEvent(actor.companyId(), newId, "VERSION_CREATED", "Desde v" + row.plan().version(), actor.userId(),
                actor.displayName(), now);
        return support.detail(actor, newId);
    }
}
