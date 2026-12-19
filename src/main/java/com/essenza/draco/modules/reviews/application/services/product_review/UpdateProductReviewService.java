package com.essenza.draco.modules.reviews.application.services.product_review;

import com.essenza.draco.modules.reviews.application.dto.product_review.ProductReviewDto;
import com.essenza.draco.modules.reviews.application.dto.product_review.UpdateProductReviewDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.reviews.application.input.product_review.UpdateProductReviewUseCase;

/** Edita la reseña y vuelve a aplicar la moderación automática. */
@Service
public class UpdateProductReviewService implements UpdateProductReviewUseCase {

    private final ProductReviewSupport support;

    public UpdateProductReviewService(ProductReviewSupport support) {
        this.support = support;
    }

    @Override
    @Transactional
    public ProductReviewDto update(Long id, UpdateProductReviewDto input) {
        ProductReviewDto updated = support.repository.update(id, input);
        support.applyAutomaticModeration(id, updated);
        return support.repository.findById(id).orElse(updated);
    }
}
