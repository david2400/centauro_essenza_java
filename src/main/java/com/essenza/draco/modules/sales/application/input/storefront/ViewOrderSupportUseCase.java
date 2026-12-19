package com.essenza.draco.modules.sales.application.input.storefront;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSupportDtos.OrderSupportDto;

/** Conversación del comprador sobre cada subpedido de su compra (enlace privado). */
public interface ViewOrderSupportUseCase {

    OrderSupportDto view(String token, String clientKey);
}
