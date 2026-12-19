package com.essenza.draco.modules.sales.application.input.storefront;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSupportDtos.OrderClaimRequest;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSupportDtos.OrderSupportDto;

/** Abre un reclamo sobre un subpedido de vendedor externo (sigue el flujo de disputas). */
public interface OpenOrderClaimUseCase {

    OrderSupportDto claim(String token, OrderClaimRequest request, String clientKey);
}
