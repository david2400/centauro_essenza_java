package com.essenza.draco.modules.sales.application.services.storefront;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ReviewableDto;
import com.essenza.draco.modules.sales.application.input.storefront.ListReviewableProductsUseCase;

@Service
public class ListReviewableProductsService implements ListReviewableProductsUseCase {

    private final StorefrontSupport support;

    public ListReviewableProductsService(StorefrontSupport support) {
        this.support = support;
    }

    /** Productos de la compra que el comprador puede calificar (la compra debe estar entregada), con el estado de su reseña. */
    @Override
    @Transactional(readOnly = true)
    public List<ReviewableDto> reviewable(String token, String clientKey) {
        long company = support.company();
        long purchaseId = support.purchaseOf(token, company, clientKey);
        if (support.reviews == null || !support.paidPurchase(company, purchaseId)) {
            return List.of();
        }
        Map<Long, String> products = support.reviews.purchasedProducts(purchaseId);
        Map<Long, String> statuses = support.reviews.buyer(purchaseId).map(b -> support.reviews.reviewStatuses(b.email(), products.keySet()))
                .orElse(Map.of());
        Map<Long, String> slugs = support.reviews.slugs(products.keySet());
        return products.entrySet().stream().map(e -> new ReviewableDto(e.getKey(), e.getValue(), statuses.containsKey(e.getKey()),
                statuses.get(e.getKey()), slugs.get(e.getKey()))).toList();
    }
}
