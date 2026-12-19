package com.essenza.draco.modules.reviews.application.services.product_review;

import java.util.List;

import com.essenza.draco.modules.reviews.application.dto.product_review.ProductReviewDto;
import com.essenza.draco.modules.reviews.application.dto.product_review.ProductReviewFiltersDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.reviews.application.input.product_review.SearchProductReviewsUseCase;

/** Reseñas por filtros; sin filtros devuelve todas. */
@Service
public class SearchProductReviewsService implements SearchProductReviewsUseCase {

    private final ProductReviewSupport support;

    public SearchProductReviewsService(ProductReviewSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductReviewDto> search(ProductReviewFiltersDto filters) {
        if (filters == null || support.isEmptyFilters(filters)) {
            return support.repository.findAll();
        }
        return support.repository.findByFilters(filters);
    }
}
