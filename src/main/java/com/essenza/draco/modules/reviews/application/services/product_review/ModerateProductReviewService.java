package com.essenza.draco.modules.reviews.application.services.product_review;

import com.essenza.draco.modules.reviews.application.dto.product_review.ModerateProductReviewDto;
import com.essenza.draco.modules.reviews.application.dto.product_review.ProductReviewDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.reviews.application.input.product_review.ModerateProductReviewUseCase;

/** Moderación manual: estado, notas y respuesta de la tienda saneada. */
@Service
public class ModerateProductReviewService implements ModerateProductReviewUseCase {

    private final ProductReviewSupport support;

    public ModerateProductReviewService(ProductReviewSupport support) {
        this.support = support;
    }

    @Override
    @Transactional
    public ProductReviewDto moderate(Long id, ModerateProductReviewDto input) {
        boolean updated = support.repository.updateModerationStatus(id,
                input.getModerationStatus(),
                input.getModerationNotes(),
                input.getIsApproved());

        if (!updated) {
            throw new IllegalArgumentException("Product review not found: " + id);
        }
        if (input.getStoreResponse() != null) {
            String response = input.getStoreResponse().strip().replaceAll("[\\p{Cntrl}&&[^\\n]]", "");
            support.repository.updateStoreResponse(id, response.isEmpty() ? null : response, java.time.LocalDateTime.now(java.time.ZoneOffset.UTC));
        }

        return support.repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product review not found: " + id));
    }
}
