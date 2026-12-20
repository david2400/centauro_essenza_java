package com.essenza.draco.modules.marketplace.application.input.seller_account;

import com.essenza.draco.modules.marketplace.domain.dto.BillingDtos.SellerAccountDto;
import com.essenza.draco.modules.marketplace.domain.dto.BillingDtos.SellerPaymentRequest;

/** Registra un pago recibido del vendedor. Idempotente por clave de operación. */
public interface RegisterSellerPaymentUseCase {

    SellerAccountDto registerPayment(long sellerId, SellerPaymentRequest request);
}
