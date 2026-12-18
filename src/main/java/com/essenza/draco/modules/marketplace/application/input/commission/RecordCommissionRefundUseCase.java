package com.essenza.draco.modules.marketplace.application.input.commission;

import java.math.BigDecimal;

/** Reversa de comisión por reembolso, en una transacción propia tras el commit de la devolución. */
public interface RecordCommissionRefundUseCase {

    void refundedAfterCommit(Long devolutionId, Long orderId, BigDecimal refunded);
}
