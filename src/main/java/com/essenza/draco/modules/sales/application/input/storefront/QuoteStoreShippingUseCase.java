package com.essenza.draco.modules.sales.application.input.storefront;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ShippingQuoteDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ShippingRequest;

/** Opciones de envío para el destino y el carrito; el checkout vuelve a cotizar. */
public interface QuoteStoreShippingUseCase {

    ShippingQuoteDto shipping(ShippingRequest request, String clientKey);
}
