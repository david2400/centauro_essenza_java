package com.essenza.draco.modules.marketplace.application.services.commission;

import com.essenza.draco.modules.marketplace.application.input.commission.RefundCommissionUseCase;
import java.math.BigDecimal;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.input.commission.RecordCommissionRefundUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.AssignmentStore;
import com.essenza.draco.modules.marketplace.application.output.repository.CommissionStore;
import com.essenza.draco.modules.marketplace.application.output.repository.CommissionStore.CommissionRow;
import com.essenza.draco.modules.marketplace.application.services.AgreedTerms;
import com.essenza.draco.modules.marketplace.application.services.AgreedTerms.InForce;
import com.essenza.draco.modules.marketplace.domain.billing.CommissionRules;
import com.essenza.draco.modules.marketplace.domain.billing.CommissionRules.Status;

/** Reverso de comisión por el reembolso de una devolución, según la política del plan. Idempotente por devolución. */
@Service
@Transactional
public class RecordCommissionRefundService implements RefundCommissionUseCase, RecordCommissionRefundUseCase {

    private final CommissionStore commissions;
    private final AssignmentStore assignments;
    private final CommissionSupport support;

    public RecordCommissionRefundService(CommissionStore commissions, AssignmentStore assignments, CommissionSupport support) {
        this.commissions = commissions;
        this.assignments = assignments;
        this.support = support;
    }

    /**
     * Reembolso de una devolución: reversa según la política del plan. {@code refunded} incluye
     * impuestos (es lo que se le devolvió al comprador). Idempotente por devolución.
     */
    public void refunded(Long devolutionId, Long orderId, BigDecimal refunded) {
        if (devolutionId == null || orderId == null || refunded == null || refunded.signum() <= 0) {
            return;
        }
        Optional<CommissionRow> found = commissions.byOrder(orderId, true);
        if (found.isEmpty() || found.get().status() == Status.VOIDED || found.get().status() == Status.REVIEW) {
            return;
        }
        CommissionRow c = found.get();
        Optional<InForce> terms = AgreedTerms.byId(assignments, c.companyId(), c.sellerId(), c.assignmentId());
        if (terms.isEmpty()) {
            return;
        }
        BigDecimal buyerTotal = c.itemsSubtotal().subtract(c.discount()).add(c.shipping()).add(c.taxes());
        BigDecimal refundedBase = CommissionRules.refundedBase(refunded, buyerTotal, c.base(), c.currency());
        support.reverse(c, terms.get().terms(), refundedBase, "REFUND", "REFUND:" + devolutionId,
                "Devolución #" + devolutionId, support.clock.instant());
    }

    /** Igual que el reverso directo, en una transacción propia (tras el commit de la devolución). */
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void refundedAfterCommit(Long devolutionId, Long orderId, BigDecimal refunded) {
        refunded(devolutionId, orderId, refunded);
    }
}
