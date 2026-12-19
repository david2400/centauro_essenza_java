package com.essenza.draco.modules.sales.application.services.storefront;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.BrandProfileDto;
import com.essenza.draco.modules.sales.application.input.storefront.GetStoreBrandUseCase;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontReadStore;
import com.essenza.draco.shared.exceptions.NotFoundException;

@Service
public class GetStoreBrandService implements GetStoreBrandUseCase {

    private final StorefrontSupport support;

    public GetStoreBrandService(StorefrontSupport support) {
        this.support = support;
    }

    /** Página pública de una marca con productos a la venta. */
    @Override
    @Transactional(readOnly = true)
    public BrandProfileDto brand(String slugOrId) {
        long company = support.company();
        if (slugOrId == null || !slugOrId.matches("[A-Za-z0-9-]{1,160}")) {
            throw new NotFoundException("Marca no encontrada.");
        }
        StorefrontReadStore.BrandProfileRow row = support.read.brand(company, support.currency, slugOrId)
                .orElseThrow(() -> new NotFoundException("Marca no encontrada."));
        return new BrandProfileDto(row.id(), row.name(), row.slug(), StorefrontSupport.blankToNull(row.description()), row.products());
    }
}
