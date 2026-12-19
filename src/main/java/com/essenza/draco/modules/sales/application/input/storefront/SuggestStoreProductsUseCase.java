package com.essenza.draco.modules.sales.application.input.storefront;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.SuggestDto;

/** Sugerencias del buscador: productos por relevancia y categorías y marcas por nombre. */
public interface SuggestStoreProductsUseCase {

    SuggestDto suggest(String q);
}
