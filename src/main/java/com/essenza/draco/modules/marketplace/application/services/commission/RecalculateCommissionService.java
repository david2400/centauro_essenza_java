package com.essenza.draco.modules.marketplace.application.services.commission;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.domain.dto.BillingDtos.CommissionDto;
import com.essenza.draco.modules.marketplace.application.input.commission.RecalculateCommissionUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.AssignmentStore;
import com.essenza.draco.modules.marketplace.application.output.repository.CommissionStore;
import com.essenza.draco.modules.marketplace.application.output.repository.CommissionStore.CommissionRow;
import com.essenza.draco.modules.marketplace.application.services.AgreedTerms;
import com.essenza.draco.modules.marketplace.application.services.AgreedTerms.InForce;
import com.essenza.draco.modules.marketplace.domain.MarketplaceRuleViolation;
import com.essenza.draco.modules.marketplace.domain.billing.CommissionRules;
import com.essenza.draco.modules.marketplace.domain.billing.CommissionRules.Status;
import com.essenza.draco.modules.marketplace.domain.plan.PlanTerms;
import com.essenza.draco.modules.marketplace.domain.plan.SaleAmounts;
import com.essenza.draco.modules.marketplace.domain.plan.SaleCharge;
import com.essenza.draco.shared.exceptions.NotFoundException;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/**
 * Recalcula una comisión en revisión (p. ej. después de asignar el plan que faltaba). Usa los
 * importes guardados de la venta y la vigencia en curso el día del pago. Si sigue sin poder
 * calcularse, queda en revisión con el motivo actualizado.
 */
@Service
@Transactional
public class RecalculateCommissionService implements RecalculateCommissionUseCase {

    private final CommissionStore commissions;
    private final AssignmentStore assignments;
    private final ActorProvider actors;
    private final Clock clock;
    private final CommissionSupport support;

    public RecalculateCommissionService(CommissionStore commissions, AssignmentStore assignments, ActorProvider actors,
                                        Clock marketplaceClock, CommissionSupport support) {
        this.commissions = commissions;
        this.assignments = assignments;
        this.actors = actors;
        this.clock = marketplaceClock;
        this.support = support;
    }

    @Override
    public CommissionDto recalculate(long commissionId) {
        RequestActor actor = actors.current().require(MarketplacePermissions.BILLING_MANAGE);
        CommissionRow c = commissions.find(actor.companyId(), commissionId, true)
                .orElseThrow(() -> new NotFoundException("No se encontró la comisión " + commissionId + "."));
        MarketplaceRuleViolation.check(c.status() == Status.REVIEW, "Solo se recalculan comisiones en revisión.");
        Instant now = clock.instant();
        Optional<InForce> inForce = AgreedTerms.on(assignments, c.companyId(), c.sellerId(), c.paidOn());
        String reason = null;
        if (inForce.isEmpty()) {
            reason = "El vendedor no tenía un plan vigente el " + c.paidOn() + ".";
        } else if (!inForce.get().terms().currency().equalsIgnoreCase(c.currency())) {
            reason = "El plan cobra en " + inForce.get().terms().currency() + " y la venta fue en " + c.currency() + ".";
        }
        SaleCharge charge = null;
        if (reason == null) {
            try {
                charge = inForce.get().terms().chargeFor(SaleAmounts.of(c.currency(), c.itemsSubtotal(), c.discount(),
                        c.shipping(), c.taxes()));
            } catch (MarketplaceRuleViolation ex) {
                reason = ex.getMessage();
            }
        }
        if (reason != null) {
            commissions.recalculated(support.withCalculation(c, c.assignmentId(), c.planCode(), c.base(), c.percent(),
                    c.percentPart(), c.fixedPart(), c.amount(), c.accrualEvent(), c.returnWindowDays(), null, Status.REVIEW,
                    CommissionSupport.clip(reason, 300)), now);
            return CommissionSupport.toDto(commissions.find(actor.companyId(), commissionId, false).orElseThrow());
        }
        PlanTerms terms = inForce.get().terms();
        LocalDate accrueOn = CommissionRules.accrueOn(terms.accrualEvent(), c.paidOn(), c.deliveredOn(), terms.returnWindowDays());
        CommissionRow next = support.withCalculation(c, inForce.get().assignment().id(), inForce.get().assignment().planCode(),
                charge.base(), terms.commissionPercent(), charge.percentPart(), charge.fixedPart(), charge.total(),
                terms.accrualEvent().name(), terms.returnWindowDays(), accrueOn, Status.PENDING, null);
        commissions.recalculated(next, now);
        if (CommissionRules.isDue(accrueOn, LocalDate.now(clock))) {
            support.accrue(commissions.find(actor.companyId(), commissionId, true).orElseThrow(), now);
        }
        return CommissionSupport.toDto(commissions.find(actor.companyId(), commissionId, false).orElseThrow());
    }
}
