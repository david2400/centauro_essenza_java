package com.essenza.draco.modules.sales.application.services.storefront;

import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.PageDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ProductCardDto;
import com.essenza.draco.modules.sales.application.input.storefront.SearchStoreProductsUseCase;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontReadStore;
import com.essenza.draco.modules.sales.application.services.storefront.StorefrontService.CatalogQuery;
import com.essenza.draco.modules.sales.domain.model.order.OrderRuleViolation;

@Service
public class SearchStoreProductsService implements SearchStoreProductsUseCase {

    private final StorefrontSupport support;

    public SearchStoreProductsService(StorefrontSupport support) {
        this.support = support;
    }

    /** Catálogo con todos los filtros (incluidos ofertas, condición y calificación). */
    @Override
    @Transactional(readOnly = true)
    public PageDto<ProductCardDto> search(CatalogQuery query, String sort, Integer page, Integer size) {
        long company = support.company();
        StorefrontReadStore.SearchFilter filter = support.filter(query);
        int p = page == null || page < 0 ? 0 : Math.min(page, 1000);
        int s = size == null || size <= 0 ? 24 : Math.min(size, StorefrontSupport.MAX_PAGE);
        String order = sort == null || sort.isBlank() ? (filter.like() != null ? "RELEVANCE" : "NEWEST")
                : sort.trim().toUpperCase(Locale.ROOT);
        if (!StorefrontSupport.SORTS.contains(order)) {
            throw new OrderRuleViolation("Orden no válido: " + sort + ".");
        }
        StorefrontReadStore.ProductPage found = support.read.search(company, support.currency, filter, order, p * s, s);
        return new PageDto<>(support.cards(company, found.ids()), p, s, found.total());
    }
}
