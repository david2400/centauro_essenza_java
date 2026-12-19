package com.essenza.draco.modules.sales.application.services.storefront;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CategoryDto;
import com.essenza.draco.modules.sales.application.input.storefront.ListStoreCategoriesUseCase;

@Service
public class ListStoreCategoriesService implements ListStoreCategoriesUseCase {

    private final StorefrontSupport support;

    public ListStoreCategoriesService(StorefrontSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryDto> categories() {
        return support.read.categories(support.company(), support.currency).stream()
                .map(c -> new CategoryDto(c.id(), c.name(), c.slug(), c.products())).toList();
    }
}
