package com.essenza.draco.modules.sales.application.services.storefront;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ProductCardDto;
import com.essenza.draco.modules.sales.application.input.storefront.GetStoreCardsUseCase;
import com.essenza.draco.modules.sales.domain.model.order.OrderRuleViolation;

@Service
public class GetStoreCardsService implements GetStoreCardsUseCase {

    private final StorefrontSupport support;

    public GetStoreCardsService(StorefrontSupport support) {
        this.support = support;
    }

    /**
     * Tarjetas de los productos pedidos (favoritos, vistos), en el mismo orden. Los que ya no se venden se omiten, igual
     * que en el catálogo.
     */
    @Override
    @Transactional(readOnly = true)
    public List<ProductCardDto> cards(List<Long> ids) {
        long company = support.company();
        List<Long> clean = ids == null ? List.of() : ids.stream().filter(id -> id != null && id > 0).distinct().toList();
        if (clean.size() > StorefrontSupport.MAX_CARDS) {
            throw new OrderRuleViolation("Se pueden pedir hasta " + StorefrontSupport.MAX_CARDS + " productos.");
        }
        return clean.isEmpty() ? List.of() : support.cards(company, clean);
    }
}
