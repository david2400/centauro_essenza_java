package com.essenza.draco.modules.recommendations.application.services.product_recommendation;

import com.essenza.draco.modules.recommendations.application.dto.product_recommendation.CreateProductRecommendationDto;
import com.essenza.draco.modules.recommendations.application.dto.product_recommendation.ProductRecommendationDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.recommendations.application.input.product_recommendation.CreateProductRecommendationUseCase;
import com.essenza.draco.modules.recommendations.application.output.repository.ProductRecommendationRepository;

/** Crea el registro con sus valores por defecto. */
@Service
public class CreateProductRecommendationService implements CreateProductRecommendationUseCase {

    private final ProductRecommendationRepository repository;

    public CreateProductRecommendationService(ProductRecommendationRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public ProductRecommendationDto create(CreateProductRecommendationDto input) {
        if (input.getScore() == null) {
            input.setScore(java.math.BigDecimal.valueOf(0.5));
        }
        if (input.getRecommendationType() == null) {
            input.setRecommendationType("CUSTOM");
        }
        input.setIsClicked(input.getIsClicked() != null && input.getIsClicked());
        input.setIsPurchased(input.getIsPurchased() != null && input.getIsPurchased());
        return repository.create(input);
    }
}
