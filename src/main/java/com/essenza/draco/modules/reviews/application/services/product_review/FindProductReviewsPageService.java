package com.essenza.draco.modules.reviews.application.services.product_review;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.essenza.draco.modules.reviews.application.dto.product_review.ProductReviewDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.reviews.application.input.product_review.FindProductReviewsPageUseCase;

/** Reseñas con paginado en servidor. */
@Service
public class FindProductReviewsPageService implements FindProductReviewsPageUseCase {

    private final ProductReviewSupport support;

    public FindProductReviewsPageService(ProductReviewSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductReviewDto> findPage(Pageable pageable) {
        return support.repository.findPage(pageable);
    }
}
