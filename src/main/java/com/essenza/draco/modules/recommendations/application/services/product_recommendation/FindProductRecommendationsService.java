package com.essenza.draco.modules.recommendations.application.services.product_recommendation;

import java.util.List;

import com.essenza.draco.modules.recommendations.application.dto.product_recommendation.ProductRecommendationDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.recommendations.application.input.product_recommendation.FindProductRecommendationsUseCase;
import com.essenza.draco.modules.recommendations.application.output.repository.ProductRecommendationRepository;

/** Todos los registros. */
@Service
public class FindProductRecommendationsService implements FindProductRecommendationsUseCase {

    private final ProductRecommendationRepository repository;

    public FindProductRecommendationsService(ProductRecommendationRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductRecommendationDto> findAll() {
        return repository.findAll();
    }
}
