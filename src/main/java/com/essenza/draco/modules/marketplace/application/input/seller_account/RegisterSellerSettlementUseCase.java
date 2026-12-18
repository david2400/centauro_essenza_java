package com.essenza.draco.modules.marketplace.application.input.seller_account;

import com.essenza.draco.modules.marketplace.application.dto.BillingDtos.SellerAccountDto;
import com.essenza.draco.modules.marketplace.application.dto.BillingDtos.SellerPaymentRequest;

/** Liquida al vendedor hasta su saldo a favor. Idempotente por clave de operación. */
public interface RegisterSellerSettlementUseCase {

    SellerAccountDto registerSettlement(long sellerId, SellerPaymentRequest request);
}
