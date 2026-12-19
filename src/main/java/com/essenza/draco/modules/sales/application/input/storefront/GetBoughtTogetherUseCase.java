package com.essenza.draco.modules.sales.application.input.storefront;

import java.util.List;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ProductCardDto;

/** Lo que más se llevó en las mismas compras pagadas que este producto el último año. */
public interface GetBoughtTogetherUseCase {

    List<ProductCardDto> boughtTogether(String slugOrId, Integer size);
}
