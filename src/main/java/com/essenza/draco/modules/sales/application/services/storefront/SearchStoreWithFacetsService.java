package com.essenza.draco.modules.sales.application.services.storefront;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CatalogSearchDto;
import com.essenza.draco.modules.sales.application.input.storefront.GetStoreFacetsUseCase;
import com.essenza.draco.modules.sales.application.input.storefront.SearchStoreProductsUseCase;
import com.essenza.draco.modules.sales.application.input.storefront.SearchStoreWithFacetsUseCase;
import com.essenza.draco.modules.sales.application.services.storefront.StorefrontService.CatalogQuery;

@Service
public class SearchStoreWithFacetsService implements SearchStoreWithFacetsUseCase {

    private final SearchStoreProductsUseCase search;
    private final GetStoreFacetsUseCase facets;

    public SearchStoreWithFacetsService(SearchStoreProductsUseCase search, GetStoreFacetsUseCase facets) {
        this.search = search;
        this.facets = facets;
    }

    /** Listado y conteos de la misma búsqueda (la tienda los pide juntos: una llamada en vez de dos). */
    @Override
    @Transactional(readOnly = true)
    public CatalogSearchDto searchWithFacets(CatalogQuery query, String sort, Integer page, Integer size) {
        return new CatalogSearchDto(search.search(query, sort, page, size), facets.facets(query));
    }
}
