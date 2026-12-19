package com.essenza.draco.modules.sales.application.input.storefront;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CartQuoteDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CouponRequest;

/** Descuentos del carrito antes de pagar: promociones de la tienda y, si se escribió, el cupón. */
public interface QuoteStoreCartUseCase {

    CartQuoteDto quote(CouponRequest request, String clientKey);
}
