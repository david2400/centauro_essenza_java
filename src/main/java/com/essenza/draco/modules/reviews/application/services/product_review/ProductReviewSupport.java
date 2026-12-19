package com.essenza.draco.modules.reviews.application.services.product_review;

import org.springframework.stereotype.Service;

import com.essenza.draco.modules.reviews.application.dto.product_review.ProductReviewDto;
import com.essenza.draco.modules.reviews.application.dto.product_review.ProductReviewFiltersDto;
import com.essenza.draco.modules.reviews.application.output.repository.ProductReviewRepository;
import com.essenza.draco.modules.reviews.application.services.moderation.ReviewModerationService;

/** Moderación automática tras crear o editar y detección de filtros vacíos. */
@Service
public class ProductReviewSupport {

    final ProductReviewRepository repository;
    final ReviewModerationService moderationService;

    public ProductReviewSupport(ProductReviewRepository repository, ReviewModerationService moderationService) {
        this.repository = repository;
        this.moderationService = moderationService;
    }

    void applyAutomaticModeration(Long id, ProductReviewDto review) {
        if (review == null) {
            return;
        }
        ReviewModerationService.ModerationResult result = moderationService.moderateReview(review);
        repository.updateModerationStatus(id, result.getStatus(), result.getModerationNotes(), result.isAutoApproved());
    }

    boolean isEmptyFilters(ProductReviewFiltersDto filters) {
        return filters.getProductId() == null &&
                filters.getCustomerId() == null &&
                filters.getRating() == null &&
                filters.getOnlyApproved() == null &&
                filters.getOnlyVerifiedPurchases() == null &&
                filters.getStartDate() == null &&
                filters.getEndDate() == null;
    }
}
