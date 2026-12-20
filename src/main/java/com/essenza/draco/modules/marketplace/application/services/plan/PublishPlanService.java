package com.essenza.draco.modules.marketplace.application.services.plan;

import java.time.Clock;
import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.domain.dto.PlanDtos.PlanDto;
import com.essenza.draco.modules.marketplace.application.input.plan.PublishPlanUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.PlanStore.PlanRow;
import com.essenza.draco.modules.marketplace.domain.plan.CommercialPlan;
import com.essenza.draco.modules.marketplace.domain.plan.PlanEnums.Status;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/**
 * Publica el borrador. Si había otra versión ACTIVE del mismo código queda SUPERSEDED: quien
 * la tiene asignada la conserva; no se migra a nadie.
 */
@Service
public class PublishPlanService implements PublishPlanUseCase {

    private final PlanSupport support;
    private final ActorProvider actors;
    private final Clock clock;

    public PublishPlanService(PlanSupport support, ActorProvider actors, Clock marketplaceClock) {
        this.support = support;
        this.actors = actors;
        this.clock = marketplaceClock;
    }

    @Override
    @Transactional
    public PlanDto publish(long id, Integer lockVersion) {
        RequestActor actor = actors.current().require(MarketplacePermissions.PLANS_MANAGE);
        PlanRow row = support.load(actor, id, true);
        PlanSupport.checkLock(row, lockVersion);
        CommercialPlan published = row.plan().publish(support.today());
        Instant now = clock.instant();
        support.plans.activeVersion(actor.companyId(), published.code()).ifPresent(previous -> {
            previous.plan().supersede();
            if (!support.plans.updateStatus(actor.companyId(), previous.plan().id(), previous.lockVersion(), Status.SUPERSEDED,
                    false, actor.userId(), now)) {
                throw PlanSupport.stale();
            }
            support.plans.addEvent(actor.companyId(), previous.plan().id(), "SUPERSEDED",
                    "Reemplazado por v" + published.version() + "; las asignaciones existentes se conservan",
                    actor.userId(), actor.displayName(), now);
        });
        if (!support.plans.updateStatus(actor.companyId(), id, row.lockVersion(), Status.ACTIVE, true, actor.userId(), now)) {
            throw PlanSupport.stale();
        }
        support.plans.addEvent(actor.companyId(), id, "PUBLISHED", published.code() + " v" + published.version(),
                actor.userId(), actor.displayName(), now);
        return support.detail(actor, id);
    }
}
