package com.essenza.draco.modules.product_details.application.services.product_feature;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.product_details.application.dto.product_feature.CreateProductFeatureDto;
import com.essenza.draco.modules.product_details.application.dto.product_feature.ProductFeatureDto;
import com.essenza.draco.modules.product_details.application.input.product_feature.CreateProductFeatureUseCase;
import com.essenza.draco.modules.product_details.application.output.repository.ProductFeatureRepository;

/** CreateProductFeatureUseCase. */
@Service
public class CreateProductFeatureService implements CreateProductFeatureUseCase {

    private final ProductFeatureRepository productFeatureRepository;

    public CreateProductFeatureService(ProductFeatureRepository productFeatureRepository) {
        this.productFeatureRepository = productFeatureRepository;
    }

    @Override
    @Transactional
    public ProductFeatureDto create(CreateProductFeatureDto input) {
        return productFeatureRepository.create(input);
    }
}
