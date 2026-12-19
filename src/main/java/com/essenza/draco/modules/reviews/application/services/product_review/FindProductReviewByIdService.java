package com.essenza.draco.modules.reviews.application.services.product_review;

import java.util.Optional;

import com.essenza.draco.modules.reviews.application.dto.product_review.ProductReviewDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.reviews.application.input.product_review.FindProductReviewByIdUseCase;

/** Detalle de una reseña. */
@Service
public class FindProductReviewByIdService implements FindProductReviewByIdUseCase {

    private final ProductReviewSupport support;

    public FindProductReviewByIdService(ProductReviewSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProductReviewDto> findById(Long id) {
        return support.repository.findById(id);
    }
}
