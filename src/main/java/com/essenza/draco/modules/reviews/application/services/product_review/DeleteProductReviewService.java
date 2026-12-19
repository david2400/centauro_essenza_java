package com.essenza.draco.modules.reviews.application.services.product_review;


import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.reviews.application.input.product_review.DeleteProductReviewUseCase;

/** Elimina la reseña. */
@Service
public class DeleteProductReviewService implements DeleteProductReviewUseCase {

    private final ProductReviewSupport support;

    public DeleteProductReviewService(ProductReviewSupport support) {
        this.support = support;
    }

    @Override
    @Transactional
    public boolean deleteById(Long id) {
        return support.repository.deleteById(id);
    }
}
