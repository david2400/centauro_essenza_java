package com.essenza.draco.modules.marketplace.application.services.seller_proceeds;

import com.essenza.draco.modules.marketplace.application.input.seller_proceeds.RefundSellerProceedsUseCase;
import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Reembolso al comprador decidido en un reclamo: si la tienda cobró la orden, el vendedor deja
 * de tener a favor ese valor (hasta lo que le queda abonado por la orden).
 */
@Service
@Transactional(propagation = Propagation.REQUIRED)
public class RefundProceedsService implements RefundSellerProceedsUseCase {

    private final ProceedsSupport support;

    public RefundProceedsService(ProceedsSupport support) {
        this.support = support;
    }

    /** @return lo reversado (0 si la tienda no cobró la orden o ya no queda nada abonado) */
    public BigDecimal refund(long companyId, long sellerId, long orderId, String reference, String idempotencyKey, BigDecimal amount,
                             String note, String actorId, String actorName) {
        if (amount == null || amount.signum() <= 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal credited = support.ledger.netSaleCredits(companyId, orderId);
        BigDecimal value = amount.min(credited == null ? BigDecimal.ZERO : credited).setScale(2, RoundingMode.HALF_UP);
        if (value.signum() <= 0) {
            return BigDecimal.ZERO;
        }
        return support.post(companyId, sellerId, ProceedsSupport.REVERSAL, value, reference, idempotencyKey, note, actorId, actorName)
                ? value : BigDecimal.ZERO;
    }
}
