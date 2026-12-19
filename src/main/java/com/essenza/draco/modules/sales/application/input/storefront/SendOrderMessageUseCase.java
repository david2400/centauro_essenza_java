package com.essenza.draco.modules.sales.application.input.storefront;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSupportDtos.OrderMessageRequest;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSupportDtos.OrderSupportDto;

/** El comprador escribe sobre un subpedido desde su enlace privado. */
public interface SendOrderMessageUseCase {

    OrderSupportDto message(String token, OrderMessageRequest request, String clientKey);
}
