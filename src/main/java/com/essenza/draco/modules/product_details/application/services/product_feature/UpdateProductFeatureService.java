package com.essenza.draco.modules.product_details.application.services.product_feature;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.product_details.application.dto.product_feature.ProductFeatureDto;
import com.essenza.draco.modules.product_details.application.dto.product_feature.UpdateProductFeatureDto;
import com.essenza.draco.modules.product_details.application.input.product_feature.UpdateProductFeatureUseCase;
import com.essenza.draco.modules.product_details.application.output.repository.ProductFeatureRepository;

/** UpdateProductFeatureUseCase. */
@Service
public class UpdateProductFeatureService implements UpdateProductFeatureUseCase {

    private final ProductFeatureRepository productFeatureRepository;

    public UpdateProductFeatureService(ProductFeatureRepository productFeatureRepository) {
        this.productFeatureRepository = productFeatureRepository;
    }

    @Override
    @Transactional
    public ProductFeatureDto update(Long productId, Long featureId, UpdateProductFeatureDto input) {
        return productFeatureRepository.update(productId, featureId, input);
    }
}
