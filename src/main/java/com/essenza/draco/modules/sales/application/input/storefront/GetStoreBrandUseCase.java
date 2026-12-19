package com.essenza.draco.modules.sales.application.input.storefront;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.BrandProfileDto;

/** Página pública de una marca con productos a la venta. */
public interface GetStoreBrandUseCase {

    BrandProfileDto brand(String slugOrId);
}
