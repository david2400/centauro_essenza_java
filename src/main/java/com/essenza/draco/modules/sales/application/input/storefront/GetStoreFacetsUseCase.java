package com.essenza.draco.modules.sales.application.input.storefront;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.FacetsDto;
import com.essenza.draco.modules.sales.application.services.storefront.StorefrontService.CatalogQuery;

/** Conteos de los filtros para la búsqueda actual (los mismos filtros que la búsqueda). */
public interface GetStoreFacetsUseCase {

    FacetsDto facets(CatalogQuery query);
}
