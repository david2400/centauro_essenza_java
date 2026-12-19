package com.essenza.draco.modules.sales.application.input.storefront;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.OrderViewDto;

/** Nuevo link de pago por el saldo (el anterior venció o falló). */
public interface PayStoreOrderUseCase {

    OrderViewDto pay(String token, Long paymentMethodId, String clientKey);
}
