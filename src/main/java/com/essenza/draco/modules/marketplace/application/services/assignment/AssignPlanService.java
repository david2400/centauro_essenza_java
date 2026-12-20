package com.essenza.draco.modules.marketplace.application.services.assignment;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.domain.dto.PlanDtos.AssignPlanRequest;
import com.essenza.draco.modules.marketplace.domain.dto.PlanDtos.AssignmentDto;
import com.essenza.draco.modules.marketplace.application.input.assignment.AssignPlanUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.AssignmentStore;
import com.essenza.draco.modules.marketplace.application.output.repository.AssignmentStore.AssignmentRow;
import com.essenza.draco.modules.marketplace.application.output.repository.AssignmentStore.NewAssignment;
import com.essenza.draco.modules.marketplace.application.output.repository.PlanStore;
import com.essenza.draco.modules.marketplace.application.output.repository.PlanStore.PlanRow;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerStore;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerStore.SellerRow;
import com.essenza.draco.modules.marketplace.application.services.TermsMapper;
import com.essenza.draco.modules.marketplace.application.services.seller.SellerSupport;
import com.essenza.draco.modules.marketplace.domain.MarketplaceRuleViolation;
import com.essenza.draco.modules.marketplace.domain.assignment.PlanSchedule;
import com.essenza.draco.modules.marketplace.domain.assignment.PlanSchedule.Decision;
import com.essenza.draco.modules.marketplace.domain.plan.Money;
import com.essenza.draco.modules.marketplace.domain.plan.PlanTerms;
import com.essenza.draco.modules.marketplace.domain.seller.SellerEnums.Kind;
import com.essenza.draco.modules.marketplace.domain.seller.SellerEnums.Status;
import com.essenza.draco.shared.exceptions.NotFoundException;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/**
 * Asigna un plan a un vendedor externo. Cada vigencia guarda una copia de las condiciones
 * acordadas (plan + excepciones): cambiar o versionar el plan no altera lo pactado ni lo
 * histórico. Los cambios aplican al siguiente ciclo, sin prorrateo.
 */
@Service
public class AssignPlanService implements AssignPlanUseCase {

    private final SellerStore sellers;
    private final PlanStore plans;
    private final AssignmentStore assignments;
    private final ActorProvider actors;
    private final AssignmentSupport support;

    public AssignPlanService(SellerStore sellers, PlanStore plans, AssignmentStore assignments, ActorProvider actors,
                             AssignmentSupport support) {
        this.sellers = sellers;
        this.plans = plans;
        this.assignments = assignments;
        this.actors = actors;
        this.support = support;
    }

    @Override
    @Transactional
    public AssignmentDto assign(long sellerId, AssignPlanRequest request) {
        RequestActor actor = actors.current().require(MarketplacePermissions.PLANS_ASSIGN);
        MarketplaceRuleViolation.check(request.planId() != null, "Elige el plan.");
        // Bloquea el vendedor: dos asignaciones simultáneas no pueden solaparse.
        SellerRow seller = support.seller(actor, sellerId, true);
        MarketplaceRuleViolation.check(seller.profile().kind() == Kind.EXTERNAL,
                "El vendedor propio no tiene plan comercial: no se cobra comisión a sí mismo.");
        MarketplaceRuleViolation.check(seller.status() != Status.CLOSED && seller.status() != Status.SUSPENDED,
                "No se asignan planes a vendedores " + (seller.status() == Status.CLOSED ? "cerrados." : "suspendidos."));

        boolean exception = request.overrideCommissionPercent() != null || request.overrideMonthlyFee() != null;
        String overrideReason = null;
        if (exception) {
            actor.require(MarketplacePermissions.PLANS_EXCEPTIONS);
            overrideReason = request.overrideReason() == null ? "" : request.overrideReason().trim();
            MarketplaceRuleViolation.check(overrideReason.length() >= 5 && overrideReason.length() <= 1000,
                    "Explica la excepción comercial (motivo de 5 a 1000 caracteres).");
        }
        String notes = request.notes() == null || request.notes().isBlank() ? null : request.notes().trim();
        MarketplaceRuleViolation.check(notes == null || notes.length() <= 1000, "Las notas admiten máximo 1000 caracteres.");

        // Bloquea también el plan (orden: vendedor y luego plan) para no asignar uno que se está retirando.
        PlanRow plan = plans.find(actor.companyId(), request.planId(), true)
                .orElseThrow(() -> new NotFoundException("Plan " + request.planId() + " no encontrado."));
        LocalDate today = support.today();
        List<AssignmentRow> existing = assignments.bySeller(actor.companyId(), sellerId);
        Decision decision = PlanSchedule.schedule(existing.stream().map(SellerSupport::period).toList(),
                request.startsOn(), today);
        plan.plan().checkAssignableOn(decision.startsOn());
        PlanTerms agreed = plan.plan().terms().withOverrides(
                request.overrideCommissionPercent() == null ? null : Money.percent(request.overrideCommissionPercent(), "La comisión"),
                request.overrideMonthlyFee());

        Instant now = support.clock().instant();
        if (decision.closesPeriodId() != null) {
            assignments.setEndsOn(actor.companyId(), decision.closesPeriodId(), decision.closesOn());
        }
        long id = assignments.insert(actor.companyId(), new NewAssignment(sellerId, plan.plan().id(), decision.startsOn(),
                request.overrideCommissionPercent() == null ? null : agreed.commissionPercent(),
                request.overrideMonthlyFee() == null ? null : agreed.monthlyFee(), overrideReason,
                exception ? actor.userId() : null, TermsMapper.toJson(agreed), notes), actor.userId(), now);
        String detail = plan.plan().code() + " v" + plan.plan().version() + " desde " + decision.startsOn()
                + (exception ? " con excepción" : "");
        sellers.addEvent(actor.companyId(), sellerId, decision.startsOn().isAfter(today) ? "PLAN_SCHEDULED" : "PLAN_ASSIGNED",
                null, null, overrideReason, detail, actor.userId(), actor.displayName(), now);
        return assignments.bySeller(actor.companyId(), sellerId).stream().filter(a -> a.id() == id).findFirst()
                .map(a -> AssignmentSupport.toDto(a, today)).orElseThrow();
    }
}
