package com.essenza.draco.modules.marketplace.application.services.plan;

import java.time.Clock;
import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.domain.dto.PlanDtos.PlanDto;
import com.essenza.draco.modules.marketplace.application.input.plan.RetirePlanUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.PlanStore.PlanRow;
import com.essenza.draco.modules.marketplace.domain.plan.PlanEnums.Status;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Retira el plan; las asignaciones existentes se conservan. */
@Service
public class RetirePlanService implements RetirePlanUseCase {

    private final PlanSupport support;
    private final ActorProvider actors;
    private final Clock clock;

    public RetirePlanService(PlanSupport support, ActorProvider actors, Clock marketplaceClock) {
        this.support = support;
        this.actors = actors;
        this.clock = marketplaceClock;
    }

    @Override
    @Transactional
    public PlanDto retire(long id, Integer lockVersion) {
        RequestActor actor = actors.current().require(MarketplacePermissions.PLANS_MANAGE);
        PlanRow row = support.load(actor, id, true);
        PlanSupport.checkLock(row, lockVersion);
        row.plan().retire();
        Instant now = clock.instant();
        if (!support.plans.updateStatus(actor.companyId(), id, row.lockVersion(), Status.RETIRED, false, actor.userId(), now)) {
            throw PlanSupport.stale();
        }
        support.plans.addEvent(actor.companyId(), id, "RETIRED", "Las asignaciones existentes se conservan", actor.userId(),
                actor.displayName(), now);
        return support.detail(actor, id);
    }
}
