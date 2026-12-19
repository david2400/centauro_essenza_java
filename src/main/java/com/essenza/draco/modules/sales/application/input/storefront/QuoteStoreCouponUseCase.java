package com.essenza.draco.modules.sales.application.input.storefront;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CouponQuoteDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CouponRequest;

/** Vista previa de un cupón para el carrito; no reserva nada y el checkout lo vuelve a validar. */
public interface QuoteStoreCouponUseCase {

    CouponQuoteDto coupon(CouponRequest request, String clientKey);
}
