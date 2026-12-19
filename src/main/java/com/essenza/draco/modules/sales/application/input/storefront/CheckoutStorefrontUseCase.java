package com.essenza.draco.modules.sales.application.input.storefront;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CheckoutRequest;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CheckoutResultDto;

/** Crea la compra (un subpedido por vendedor), el enlace de seguimiento y el link de pago, en una transacción. */
public interface CheckoutStorefrontUseCase {

    CheckoutResultDto checkout(CheckoutRequest request, String clientKey);
}
