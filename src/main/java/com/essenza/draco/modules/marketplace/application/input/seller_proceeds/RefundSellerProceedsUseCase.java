package com.essenza.draco.modules.marketplace.application.input.seller_proceeds;

import java.math.BigDecimal;

/** Reversa de abonos del vendedor por un reembolso, con llave de idempotencia. */
public interface RefundSellerProceedsUseCase {

    BigDecimal refund(long companyId, long sellerId, long orderId, String reference, String idempotencyKey, BigDecimal amount,
                      String note, String actorId, String actorName);
}
