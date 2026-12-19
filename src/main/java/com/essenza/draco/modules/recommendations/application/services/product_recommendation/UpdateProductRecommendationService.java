package com.essenza.draco.modules.recommendations.application.services.product_recommendation;

import com.essenza.draco.modules.recommendations.application.dto.product_recommendation.UpdateProductRecommendationDto;
import com.essenza.draco.modules.recommendations.application.dto.product_recommendation.ProductRecommendationDto;
import com.essenza.draco.shared.exceptions.NotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.recommendations.application.input.product_recommendation.UpdateProductRecommendationUseCase;
import com.essenza.draco.modules.recommendations.application.output.repository.ProductRecommendationRepository;

/** Edita el registro; exige que exista. */
@Service
public class UpdateProductRecommendationService implements UpdateProductRecommendationUseCase {

    private final ProductRecommendationRepository repository;

    public UpdateProductRecommendationService(ProductRecommendationRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public ProductRecommendationDto update(Long id, UpdateProductRecommendationDto input) {
        repository.findById(id).orElseThrow(() -> new NotFoundException("Recommendation not found: " + id));
        return repository.update(id, input);
    }
}
