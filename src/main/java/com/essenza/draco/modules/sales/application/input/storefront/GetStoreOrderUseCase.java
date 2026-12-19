package com.essenza.draco.modules.sales.application.input.storefront;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.OrderViewDto;

/** Estado del pedido por el enlace privado. */
public interface GetStoreOrderUseCase {

    OrderViewDto order(String token, String clientKey);
}
