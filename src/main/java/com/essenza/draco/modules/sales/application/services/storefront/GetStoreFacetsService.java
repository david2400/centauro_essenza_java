package com.essenza.draco.modules.sales.application.services.storefront;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.AttributeFacetDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.FacetOptionDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.FacetsDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.PriceRangeDto;
import com.essenza.draco.modules.sales.application.input.storefront.GetStoreFacetsUseCase;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontReadStore;
import com.essenza.draco.modules.sales.application.services.storefront.StorefrontService.CatalogQuery;

@Service
public class GetStoreFacetsService implements GetStoreFacetsUseCase {

    private final StorefrontSupport support;

    public GetStoreFacetsService(StorefrontSupport support) {
        this.support = support;
    }

    /** Conteos de los filtros para la búsqueda actual (los mismos filtros que la búsqueda). */
    @Override
    @Transactional(readOnly = true)
    public FacetsDto facets(CatalogQuery query) {
        long company = support.company();
        StorefrontReadStore.Facets f = support.read.facets(company, support.currency, support.filter(query));
        List<FacetOptionDto> conditions = f.conditions().entrySet().stream().filter(e -> e.getValue() > 0)
                .map(e -> new FacetOptionDto(e.getKey(), StorefrontSupport.CONDITION_LABELS.get(e.getKey()), e.getValue())).toList();
        List<FacetOptionDto> ratings = new ArrayList<>();
        if (f.rating4() > 0) {
            ratings.add(new FacetOptionDto("4", "4 estrellas o más", f.rating4()));
        }
        if (f.rating3() > 0) {
            ratings.add(new FacetOptionDto("3", "3 estrellas o más", f.rating3()));
        }
        return new FacetsDto(
                f.categories().stream().map(c -> new FacetOptionDto(String.valueOf(c.id()), c.name(), c.products())).toList(),
                f.brands().stream().map(b -> new FacetOptionDto(String.valueOf(b.id()), b.name(), b.products())).toList(),
                f.deals(), conditions, ratings,
                f.prices().stream().map(r -> new PriceRangeDto(r.min(), r.max(), r.products())).toList(),
                f.attributes().stream().map(a -> new AttributeFacetDto(a.id(), a.name(), a.options().stream()
                        .map(o -> new FacetOptionDto(String.valueOf(o.id()), o.name(), o.products())).toList())).toList());
    }
}
