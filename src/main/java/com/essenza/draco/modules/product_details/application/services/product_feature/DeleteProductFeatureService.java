package com.essenza.draco.modules.product_details.application.services.product_feature;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import com.essenza.draco.modules.product_details.application.input.product_feature.DeleteProductFeatureUseCase;
import com.essenza.draco.modules.product_details.application.output.repository.ProductFeatureRepository;

/** DeleteProductFeatureUseCase. */
@Service
public class DeleteProductFeatureService implements DeleteProductFeatureUseCase {

    private final ProductFeatureRepository productFeatureRepository;

    public DeleteProductFeatureService(ProductFeatureRepository productFeatureRepository) {
        this.productFeatureRepository = productFeatureRepository;
    }

    @Override
    @Transactional
    public boolean deleteById(Long productId, Long featureId) {
        return true;
    }
}
