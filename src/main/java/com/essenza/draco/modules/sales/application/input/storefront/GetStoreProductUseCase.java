package com.essenza.draco.modules.sales.application.input.storefront;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ProductDetailDto;

/** Ficha pública del producto con SKU, opciones de compra, reputación y promociones. */
public interface GetStoreProductUseCase {

    ProductDetailDto product(String slugOrId);
}
