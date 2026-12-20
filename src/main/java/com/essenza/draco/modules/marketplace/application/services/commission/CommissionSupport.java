package com.essenza.draco.modules.marketplace.application.services.commission;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.essenza.draco.modules.marketplace.domain.dto.BillingDtos.CommissionDto;
import com.essenza.draco.modules.marketplace.application.output.repository.AssignmentStore;
import com.essenza.draco.modules.marketplace.application.output.repository.CommissionStore;
import com.essenza.draco.modules.marketplace.application.output.repository.CommissionStore.CommissionRow;
import com.essenza.draco.modules.marketplace.application.output.repository.CommissionStore.SellerRef;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerLedgerStore;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerLedgerStore.NewEntry;
import com.essenza.draco.modules.marketplace.application.services.AgreedTerms;
import com.essenza.draco.modules.marketplace.application.services.AgreedTerms.InForce;
import com.essenza.draco.modules.marketplace.domain.MarketplaceRuleViolation;
import com.essenza.draco.modules.marketplace.domain.billing.CommissionRules;
import com.essenza.draco.modules.marketplace.domain.billing.CommissionRules.Status;
import com.essenza.draco.modules.marketplace.domain.plan.Money;
import com.essenza.draco.modules.marketplace.domain.plan.PlanEnums.AccrualEvent;
import com.essenza.draco.modules.marketplace.domain.plan.PlanTerms;
import com.essenza.draco.modules.marketplace.domain.plan.SaleAmounts;
import com.essenza.draco.modules.marketplace.domain.plan.SaleCharge;
import com.essenza.draco.shared.common.marketplace.SellerCommissions.SaleChange;

/**
 * Lógica compartida de las comisiones de marketplace: creación con las condiciones vigentes el día
 * del pago, entrega, cancelación, reverso y devengo. Un fallo al calcular no tumba la venta: la
 * comisión queda en REVIEW.
 */
@Service
public class CommissionSupport {

    static final String SYSTEM = "system";

    final CommissionStore commissions;
    final SellerLedgerStore ledger;
    final AssignmentStore assignments;
    final Clock clock;

    public CommissionSupport(CommissionStore commissions, SellerLedgerStore ledger, AssignmentStore assignments,
                             Clock marketplaceClock) {
        this.commissions = commissions;
        this.ledger = ledger;
        this.assignments = assignments;
        this.clock = marketplaceClock;
    }

    void create(SellerRef seller, SaleChange change, Instant at) {
        LocalDate paidOn = LocalDate.ofInstant(at, clock.getZone());
        Optional<InForce> inForce = AgreedTerms.on(assignments, seller.companyId(), seller.id(), paidOn);
        String currency = change.currency() == null ? "COP" : change.currency();
        if (inForce.isEmpty()) {
            insertReview(seller, change, currency, paidOn, null, null, "El vendedor no tenía un plan vigente el " + paidOn + ".", at);
            return;
        }
        PlanTerms terms = inForce.get().terms();
        if (!terms.currency().equalsIgnoreCase(currency)) {
            insertReview(seller, change, currency, paidOn, inForce.get(), null,
                    "El plan cobra en " + terms.currency() + " y la venta fue en " + currency + ".", at);
            return;
        }
        SaleAmounts sale;
        try {
            sale = SaleAmounts.of(currency, change.itemsSubtotal(), change.discount(), change.shipping(), change.taxes());
        } catch (MarketplaceRuleViolation ex) {
            insertReview(seller, change, currency, paidOn, inForce.get(), null, ex.getMessage(), at);
            return;
        }
        SaleCharge charge = terms.chargeFor(sale);
        LocalDate accrueOn = CommissionRules.accrueOn(terms.accrualEvent(), paidOn, null, terms.returnWindowDays());
        CommissionRow row = new CommissionRow(null, seller.companyId(), seller.id(), seller.name(), change.orderId(),
                change.purchaseId(), change.orderNumber(), inForce.get().assignment().id(), inForce.get().assignment().planCode(),
                currency, sale.itemsSubtotal(), sale.discount(), sale.shipping(), sale.taxes(), charge.base(),
                terms.commissionPercent(), charge.percentPart(), charge.fixedPart(), charge.total(), Money.zero(currency),
                terms.accrualEvent().name(), terms.returnWindowDays(), paidOn, null, accrueOn, Status.PENDING, null, null, null,
                at);
        long id = commissions.insert(row, at);
        row = commissions.find(seller.companyId(), id, true).orElseThrow();
        if (CommissionRules.isDue(accrueOn, LocalDate.now(clock))) {
            accrue(row, at);
        }
    }

    void insertReview(SellerRef seller, SaleChange change, String currency, LocalDate paidOn, InForce inForce,
                      String accrual, String reason, Instant at) {
        BigDecimal zero = Money.zero(currency.length() == 3 ? currency : "COP");
        commissions.insert(new CommissionRow(null, seller.companyId(), seller.id(), seller.name(), change.orderId(),
                change.purchaseId(), change.orderNumber(), inForce == null ? null : inForce.assignment().id(),
                inForce == null ? null : inForce.assignment().planCode(), currency, nz(change.itemsSubtotal()),
                nz(change.discount()), nz(change.shipping()), nz(change.taxes()), zero, BigDecimal.ZERO, zero, zero, zero, zero,
                accrual, 0, paidOn, null, null, Status.REVIEW, clip(reason, 300), null, null, at), at);
    }

    void delivered(CommissionRow c, Instant at) {
        if (c.deliveredOn() != null || (c.status() != Status.PENDING && c.status() != Status.REVIEW)) {
            return;
        }
        LocalDate deliveredOn = LocalDate.ofInstant(at, clock.getZone());
        if (c.status() == Status.REVIEW) {
            // Se guarda la entrega para que el recálculo use la fecha correcta.
            commissions.update(c.with(deliveredOn, null, Status.REVIEW, c.reversedAmount(), null, null), at);
            return;
        }
        AccrualEvent event = c.accrualEvent() == null ? null : AccrualEvent.valueOf(c.accrualEvent());
        LocalDate accrueOn = c.accrueOn() != null ? c.accrueOn()
                : CommissionRules.accrueOn(event, c.paidOn(), deliveredOn, c.returnWindowDays());
        CommissionRow next = c.with(deliveredOn, accrueOn, c.status(), c.reversedAmount(), null, null);
        commissions.update(next, at);
        if (CommissionRules.isDue(accrueOn, LocalDate.now(clock))) {
            accrue(next, at);
        }
    }

    /** Cancelada antes de ser exigible: se anula. Después: reverso como devolución total. */
    void cancelled(CommissionRow c, Instant at) {
        if (c.status() == Status.PENDING || c.status() == Status.REVIEW) {
            commissions.insertAdjustment(c.companyId(), c.id(), "CANCEL", "CANCEL:" + c.orderId(), c.base(), c.net(), false,
                    "Venta cancelada antes de ser exigible", at);
            commissions.update(c.with(c.deliveredOn(), c.accrueOn(), Status.VOIDED, c.reversedAmount(), null, at), at);
            return;
        }
        if (c.status() == Status.ACCRUED) {
            AgreedTerms.byId(assignments, c.companyId(), c.sellerId(), c.assignmentId()).ifPresent(terms ->
                    reverse(c, terms.terms(), c.base(), "CANCEL", "CANCEL:" + c.orderId(), "Venta cancelada", at));
        }
    }

    void reverse(CommissionRow c, PlanTerms terms, BigDecimal refundedBase, String kind, String sourceKey,
                 String note, Instant at) {
        SaleCharge original = new SaleCharge(c.currency(), c.base(), c.percentPart(), c.fixedPart(), c.amount());
        BigDecimal amount = terms.reversalFor(original, refundedBase, c.reversedAmount());
        boolean accrued = c.status() == Status.ACCRUED;
        if (!commissions.insertAdjustment(c.companyId(), c.id(), kind, sourceKey, refundedBase, amount,
                accrued && amount.signum() > 0, note, at)) {
            return;
        }
        if (amount.signum() == 0) {
            return;
        }
        commissions.update(c.with(c.deliveredOn(), c.accrueOn(), c.status(), c.reversedAmount().add(amount), c.accruedAt(),
                c.voidedAt()), at);
        if (accrued) {
            LocalDate today = LocalDate.now(clock);
            ledger.post(c.companyId(), new NewEntry(c.sellerId(), "COMMISSION_REVERSAL", amount.negate(), c.currency(), today,
                    null, BigDecimal.ZERO, c.orderNumber(), c.id(), null, "REV:" + sourceKey, note), SYSTEM, null, at);
        }
    }

    void accrue(CommissionRow c, Instant at) {
        BigDecimal net = c.net();
        if (net.signum() > 0) {
            Optional<InForce> terms = AgreedTerms.byId(assignments, c.companyId(), c.sellerId(), c.assignmentId());
            int grace = terms.map(t -> t.terms().graceDays()).orElse(0);
            BigDecimal interest = terms.map(t -> t.terms().lateInterestMonthlyPercent()).orElse(BigDecimal.ZERO);
            ledger.post(c.companyId(), new NewEntry(c.sellerId(), "COMMISSION", net, c.currency(), c.accrueOn(),
                    c.accrueOn().plusDays(grace), interest, c.orderNumber(), c.id(), null, "COMM:" + c.id(),
                    "Comisión " + (c.planCode() == null ? "" : c.planCode())), SYSTEM, null, at);
        }
        commissions.update(c.with(c.deliveredOn(), c.accrueOn(), Status.ACCRUED, c.reversedAmount(), at, null), at);
    }

    CommissionRow withCalculation(CommissionRow c, Long assignmentId, String planCode, BigDecimal base,
                                  BigDecimal percent, BigDecimal percentPart, BigDecimal fixedPart,
                                  BigDecimal amount, String accrualEvent, int window, LocalDate accrueOn,
                                  Status status, String reviewReason) {
        return new CommissionRow(c.id(), c.companyId(), c.sellerId(), c.sellerName(), c.orderId(), c.purchaseId(),
                c.orderNumber(), assignmentId, planCode, c.currency(), c.itemsSubtotal(), c.discount(), c.shipping(), c.taxes(),
                base, percent, percentPart, fixedPart, amount, c.reversedAmount(), accrualEvent, window, c.paidOn(),
                c.deliveredOn(), accrueOn, status, reviewReason, c.accruedAt(), c.voidedAt(), c.createdAt());
    }

    static CommissionDto toDto(CommissionRow c) {
        return new CommissionDto(c.id(), c.sellerId(), c.sellerName(), c.orderId(), c.purchaseId(), c.orderNumber(),
                c.planCode(), c.currency(), c.base(), c.percent(), c.percentPart(), c.fixedPart(), c.amount(),
                c.reversedAmount(), c.net(), c.accrualEvent(), c.paidOn(), c.deliveredOn(), c.accrueOn(), c.status().name(),
                c.reviewReason(), c.createdAt());
    }

    static BigDecimal nz(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    static String clip(String value, int max) {
        return value == null || value.length() <= max ? value : value.substring(0, max);
    }
}
