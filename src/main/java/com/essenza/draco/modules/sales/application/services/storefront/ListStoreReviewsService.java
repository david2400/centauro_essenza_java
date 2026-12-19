package com.essenza.draco.modules.sales.application.services.storefront;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ReviewDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ReviewPageDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ReviewSummaryDto;
import com.essenza.draco.modules.sales.application.input.storefront.ListStoreReviewsUseCase;
import com.essenza.draco.modules.sales.domain.model.storefront.StorefrontRules;
import com.essenza.draco.shared.exceptions.NotFoundException;

@Service
public class ListStoreReviewsService implements ListStoreReviewsUseCase {

    private final StorefrontSupport support;

    public ListStoreReviewsService(StorefrontSupport support) {
        this.support = support;
    }

    /** Reseñas aprobadas de un producto (más recientes primero) con su resumen por estrellas. */
    @Override
    @Transactional(readOnly = true)
    public ReviewPageDto reviews(String slugOrId, int page, int size) {
        support.company();
        if (slugOrId == null || !slugOrId.matches("[A-Za-z0-9-]{1,160}")) {
            throw new NotFoundException("Producto no encontrado.");
        }
        long id = support.read.productBySlug(slugOrId).orElseThrow(() -> new NotFoundException("Producto no encontrado."));
        int p = Math.max(0, Math.min(page, 500));
        int s = Math.max(1, Math.min(size <= 0 ? StorefrontSupport.REVIEW_PAGE : size, 30));
        if (support.reviews == null) {
            return new ReviewPageDto(new ReviewSummaryDto(null, 0, List.of(0L, 0L, 0L, 0L, 0L)), List.of(), p, s, 0);
        }
        Map<Integer, Long> stars = support.reviews.distribution(id);
        long total = stars.values().stream().mapToLong(Long::longValue).sum();
        BigDecimal average = total == 0 ? null : BigDecimal.valueOf(stars.entrySet().stream()
                .mapToLong(e -> e.getKey() * e.getValue()).sum()).divide(BigDecimal.valueOf(total), 1, java.math.RoundingMode.HALF_UP);
        List<Long> byStars = java.util.stream.IntStream.rangeClosed(1, 5).map(i -> 6 - i)
                .mapToObj(star -> stars.getOrDefault(star, 0L)).toList();
        List<ReviewDto> items = support.reviews.approved(id, p * s, s).stream()
                .map(r -> new ReviewDto(r.id(), StorefrontRules.publicName(r.customerName()), r.rating(),
                        StorefrontSupport.blankToNull(r.title()), r.comment(), r.date() == null ? null : r.date().toLocalDate(),
                        r.verified(), StorefrontSupport.blankToNull(r.storeResponse()),
                        r.storeResponseAt() == null ? null : r.storeResponseAt().toLocalDate()))
                .toList();
        return new ReviewPageDto(new ReviewSummaryDto(average, total, byStars), items, p, s, total);
    }
}
