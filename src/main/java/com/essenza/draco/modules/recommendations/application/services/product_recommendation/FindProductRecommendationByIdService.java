package com.essenza.draco.modules.recommendations.application.services.product_recommendation;

import java.util.Optional;

import com.essenza.draco.modules.recommendations.application.dto.product_recommendation.ProductRecommendationDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.recommendations.application.input.product_recommendation.FindProductRecommendationByIdUseCase;
import com.essenza.draco.modules.recommendations.application.output.repository.ProductRecommendationRepository;

/** Detalle del registro. */
@Service
public class FindProductRecommendationByIdService implements FindProductRecommendationByIdUseCase {

    private final ProductRecommendationRepository repository;

    public FindProductRecommendationByIdService(ProductRecommendationRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProductRecommendationDto> findById(Long id) {
        return repository.findById(id);
    }
}
