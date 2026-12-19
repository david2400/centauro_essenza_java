package com.essenza.draco.modules.sales.application.services.storefront;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.BrandDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CategoryDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ProductCardDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.SuggestDto;
import com.essenza.draco.modules.sales.application.input.storefront.ListStoreBrandsUseCase;
import com.essenza.draco.modules.sales.application.input.storefront.ListStoreCategoriesUseCase;
import com.essenza.draco.modules.sales.application.input.storefront.SearchStoreProductsUseCase;
import com.essenza.draco.modules.sales.application.input.storefront.SuggestStoreProductsUseCase;
import com.essenza.draco.modules.sales.application.services.storefront.StorefrontService.CatalogQuery;
import com.essenza.draco.modules.sales.domain.model.storefront.SearchText;

@Service
public class SuggestStoreProductsService implements SuggestStoreProductsUseCase {

    static final int SUGGEST_PRODUCTS = 5;
    static final int SUGGEST_GROUPS = 3;

    private final SearchStoreProductsUseCase search;
    private final ListStoreCategoriesUseCase categories;
    private final ListStoreBrandsUseCase brands;

    public SuggestStoreProductsService(SearchStoreProductsUseCase search, ListStoreCategoriesUseCase categories,
                                       ListStoreBrandsUseCase brands) {
        this.search = search;
        this.categories = categories;
        this.brands = brands;
    }

    /**
     * Sugerencias del buscador: productos por relevancia y las categorías y marcas cuyo nombre contiene el texto (sin
     * tildes), las de más productos primero. Con menos de 2 letras no se busca.
     */
    @Override
    @Transactional(readOnly = true)
    public SuggestDto suggest(String q) {
        String text = q == null ? "" : q.strip().replaceAll("\\s+", " ");
        if (text.length() > 80) {
            text = text.substring(0, 80);
        }
        if (text.length() < 2) {
            return new SuggestDto(List.of(), List.of(), List.of());
        }
        String needle = SearchText.fold(text);
        List<ProductCardDto> products = search.search(new CatalogQuery(text, null, null, null, null, null, false, null, null),
                "RELEVANCE", 0, SUGGEST_PRODUCTS).items();
        List<CategoryDto> categories = this.categories.categories().stream().filter(c -> SearchText.fold(c.name()).contains(needle))
                .sorted(Comparator.comparingInt(CategoryDto::products).reversed()).limit(SUGGEST_GROUPS).toList();
        List<BrandDto> brands = this.brands.brands().stream().filter(b -> SearchText.fold(b.name()).contains(needle))
                .sorted(Comparator.comparingInt(BrandDto::products).reversed()).limit(SUGGEST_GROUPS).toList();
        return new SuggestDto(products, categories, brands);
    }
}
