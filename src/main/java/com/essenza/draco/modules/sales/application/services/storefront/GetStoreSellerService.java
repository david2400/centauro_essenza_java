package com.essenza.draco.modules.sales.application.services.storefront;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.SellerProfileDto;
import com.essenza.draco.modules.sales.application.input.storefront.GetStoreSellerUseCase;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontReadStore;
import com.essenza.draco.modules.sales.domain.model.storefront.StorefrontRules;
import com.essenza.draco.shared.exceptions.NotFoundException;

@Service
public class GetStoreSellerService implements GetStoreSellerUseCase {

    private final StorefrontSupport support;

    public GetStoreSellerService(StorefrontSupport support) {
        this.support = support;
    }

    /**
     * Página pública de un vendedor: solo externos aprobados de la empresa de la tienda (los demás responden 404, igual
     * que uno que no existe). No expone documento, correo, teléfono ni dirección.
     */
    @Override
    @Transactional(readOnly = true)
    public SellerProfileDto seller(Long sellerId) {
        long company = support.company();
        if (sellerId == null || sellerId <= 0) {
            throw new NotFoundException("Vendedor no encontrado.");
        }
        StorefrontReadStore.SellerRow row = support.read.seller(company, support.currency, sellerId)
                .orElseThrow(() -> new NotFoundException("Vendedor no encontrado."));
        return new SellerProfileDto(row.id(), row.name(), row.city(), row.description(), StorefrontRules.publicWebsite(row.website()),
                row.approvedAt() == null ? null : row.approvedAt().getYear(), row.products(),
                support.reputations(company, List.of(row.id())).get(row.id()));
    }
}
