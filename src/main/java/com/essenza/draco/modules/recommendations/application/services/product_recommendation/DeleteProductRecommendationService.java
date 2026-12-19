package com.essenza.draco.modules.recommendations.application.services.product_recommendation;


import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.recommendations.application.input.product_recommendation.DeleteProductRecommendationUseCase;
import com.essenza.draco.modules.recommendations.application.output.repository.ProductRecommendationRepository;

/** Elimina el registro. */
@Service
public class DeleteProductRecommendationService implements DeleteProductRecommendationUseCase {

    private final ProductRecommendationRepository repository;

    public DeleteProductRecommendationService(ProductRecommendationRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public boolean deleteById(Long id) {
        return repository.deleteById(id);
    }
}
