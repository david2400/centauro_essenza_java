package com.essenza.draco.modules.marketplace.application.input.commission;

import java.math.BigDecimal;

/** Reversa de comisión por reembolso dentro de la transacción de la devolución. */
public interface RefundCommissionUseCase {

    void refunded(Long devolutionId, Long orderId, BigDecimal refunded);
}
