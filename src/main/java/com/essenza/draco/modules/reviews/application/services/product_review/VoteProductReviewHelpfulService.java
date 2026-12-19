package com.essenza.draco.modules.reviews.application.services.product_review;


import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.reviews.application.input.product_review.VoteProductReviewHelpfulUseCase;

/** Registra el voto de utilidad de la reseña. */
@Service
public class VoteProductReviewHelpfulService implements VoteProductReviewHelpfulUseCase {

    private final ProductReviewSupport support;

    public VoteProductReviewHelpfulService(ProductReviewSupport support) {
        this.support = support;
    }

    @Override
    @Transactional
    public boolean voteHelpful(Long id, boolean helpful) {
        return support.repository.updateHelpfulVote(id, helpful);
    }
}
