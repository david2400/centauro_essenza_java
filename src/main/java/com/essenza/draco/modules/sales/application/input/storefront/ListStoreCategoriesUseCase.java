package com.essenza.draco.modules.sales.application.input.storefront;

import java.util.List;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CategoryDto;

/** Categorías con productos a la venta en la tienda. */
public interface ListStoreCategoriesUseCase {

    List<CategoryDto> categories();
}
