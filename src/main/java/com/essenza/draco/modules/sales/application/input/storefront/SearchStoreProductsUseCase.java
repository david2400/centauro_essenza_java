package com.essenza.draco.modules.sales.application.input.storefront;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.PageDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ProductCardDto;
import com.essenza.draco.modules.sales.application.services.storefront.StorefrontService.CatalogQuery;

/** Catálogo con todos los filtros (texto, precios, ofertas, condición, calificación, marcas y atributos). */
public interface SearchStoreProductsUseCase {

    PageDto<ProductCardDto> search(CatalogQuery query, String sort, Integer page, Integer size);
}
