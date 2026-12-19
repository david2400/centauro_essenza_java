package com.essenza.draco.modules.reviews.application.services.product_review;

import java.util.List;

import com.essenza.draco.modules.reviews.application.dto.product_review.ProductReviewDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.reviews.application.input.product_review.FindProductReviewsUseCase;

/** Todas las reseñas. */
@Service
public class FindProductReviewsService implements FindProductReviewsUseCase {

    private final ProductReviewSupport support;

    public FindProductReviewsService(ProductReviewSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductReviewDto> findAll() {
        return support.repository.findAll();
    }
}
