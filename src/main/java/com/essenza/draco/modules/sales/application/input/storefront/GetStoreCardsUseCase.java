package com.essenza.draco.modules.sales.application.input.storefront;

import java.util.List;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ProductCardDto;

/** Tarjetas de los productos pedidos (favoritos, vistos), en el mismo orden. */
public interface GetStoreCardsUseCase {

    List<ProductCardDto> cards(List<Long> ids);
}
