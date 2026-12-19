package com.essenza.draco.modules.sales.application.input.storefront;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CatalogSearchDto;
import com.essenza.draco.modules.sales.application.services.storefront.StorefrontService.CatalogQuery;

/** Listado y conteos de la misma búsqueda (la tienda los pide juntos: una llamada en vez de dos). */
public interface SearchStoreWithFacetsUseCase {

    CatalogSearchDto searchWithFacets(CatalogQuery query, String sort, Integer page, Integer size);
}
