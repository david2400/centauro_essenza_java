package com.essenza.draco.modules.sales.application.services.storefront;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.BrandDto;
import com.essenza.draco.modules.sales.application.input.storefront.ListStoreBrandsUseCase;

@Service
public class ListStoreBrandsService implements ListStoreBrandsUseCase {

    private final StorefrontSupport support;

    public ListStoreBrandsService(StorefrontSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public List<BrandDto> brands() {
        return support.read.brands(support.company(), support.currency).stream()
                .map(b -> new BrandDto(b.id(), b.name(), b.products(), b.slug())).toList();
    }
}
