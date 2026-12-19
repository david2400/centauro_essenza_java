package com.essenza.draco.modules.reviews.application.services.product_review;

import com.essenza.draco.modules.reviews.application.dto.product_review.CreateProductReviewDto;
import com.essenza.draco.modules.reviews.application.dto.product_review.ProductReviewDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.reviews.application.input.product_review.CreateProductReviewUseCase;

/** Crea la reseña y aplica la moderación automática. */
@Service
public class CreateProductReviewService implements CreateProductReviewUseCase {

    private final ProductReviewSupport support;

    public CreateProductReviewService(ProductReviewSupport support) {
        this.support = support;
    }

    @Override
    @Transactional
    public ProductReviewDto create(CreateProductReviewDto input) {
        ProductReviewDto created = support.repository.create(input);
        support.applyAutomaticModeration(created.getId(), created);
        return support.repository.findById(created.getId()).orElse(created);
    }
}
