package com.essenza.draco.modules.product_details.application.services.product_feature;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.product_details.application.dto.product_feature.ProductFeatureDto;
import com.essenza.draco.modules.product_details.application.input.product_feature.FindProductFeaturesUseCase;
import com.essenza.draco.modules.product_details.application.output.repository.ProductFeatureRepository;

/** FindProductFeaturesUseCase. */
@Service
public class FindProductFeaturesService implements FindProductFeaturesUseCase {

    private final ProductFeatureRepository productFeatureRepository;

    public FindProductFeaturesService(ProductFeatureRepository productFeatureRepository) {
        this.productFeatureRepository = productFeatureRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductFeatureDto> findAll() {
        return productFeatureRepository.findAll();
    }
}
