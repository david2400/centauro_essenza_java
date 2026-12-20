package com.essenza.draco.modules.marketplace.application.services.assignment;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.application.input.assignment.CancelPlanAssignmentUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.AssignmentStore;
import com.essenza.draco.modules.marketplace.application.output.repository.AssignmentStore.AssignmentRow;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerStore;
import com.essenza.draco.modules.marketplace.application.services.seller.SellerSupport;
import com.essenza.draco.modules.marketplace.domain.MarketplaceRuleViolation;
import com.essenza.draco.modules.marketplace.domain.assignment.PlanSchedule;
import com.essenza.draco.modules.marketplace.domain.assignment.PlanSchedule.Period;
import com.essenza.draco.shared.exceptions.NotFoundException;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Cancela un cambio programado; el plan vigente vuelve a quedar sin fecha de fin. */
@Service
public class CancelPlanAssignmentService implements CancelPlanAssignmentUseCase {

    private final SellerStore sellers;
    private final AssignmentStore assignments;
    private final ActorProvider actors;
    private final AssignmentSupport support;

    public CancelPlanAssignmentService(SellerStore sellers, AssignmentStore assignments, ActorProvider actors,
                                       AssignmentSupport support) {
        this.sellers = sellers;
        this.assignments = assignments;
        this.actors = actors;
        this.support = support;
    }

    @Override
    @Transactional
    public void cancel(long sellerId, long assignmentId, String reason) {
        RequestActor actor = actors.current().require(MarketplacePermissions.PLANS_ASSIGN);
        support.seller(actor, sellerId, true);
        String text = reason == null ? "" : reason.trim();
        MarketplaceRuleViolation.check(text.length() >= 5 && text.length() <= 1000, "Escribe el motivo (5 a 1000 caracteres).");
        LocalDate today = support.today();
        List<AssignmentRow> existing = assignments.bySeller(actor.companyId(), sellerId);
        AssignmentRow target = existing.stream().filter(a -> a.id() == assignmentId).findFirst()
                .orElseThrow(() -> new NotFoundException("Asignación " + assignmentId + " no encontrada."));
        List<Period> periods = existing.stream().map(SellerSupport::period).toList();
        Optional<Period> reopen = PlanSchedule.cancel(SellerSupport.period(target), periods, today);
        Instant now = support.clock().instant();
        assignments.cancel(actor.companyId(), assignmentId, text, actor.userId(), now);
        reopen.ifPresent(p -> assignments.setEndsOn(actor.companyId(), p.id(), null));
        sellers.addEvent(actor.companyId(), sellerId, "PLAN_CANCELLED", null, null, text,
                target.planCode() + " v" + target.planVersion() + " desde " + target.startsOn(), actor.userId(),
                actor.displayName(), now);
    }
}
