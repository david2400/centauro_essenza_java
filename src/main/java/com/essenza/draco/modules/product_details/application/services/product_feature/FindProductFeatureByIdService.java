package com.essenza.draco.modules.product_details.application.services.product_feature;

import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.product_details.application.dto.product_feature.ProductFeatureDto;
import com.essenza.draco.modules.product_details.application.input.product_feature.FindProductFeatureByIdUseCase;
import com.essenza.draco.modules.product_details.application.output.repository.ProductFeatureRepository;

/** FindProductFeatureByIdUseCase. */
@Service
public class FindProductFeatureByIdService implements FindProductFeatureByIdUseCase {

    private final ProductFeatureRepository productFeatureRepository;

    public FindProductFeatureByIdService(ProductFeatureRepository productFeatureRepository) {
        this.productFeatureRepository = productFeatureRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProductFeatureDto> findById(Long productId, Long featureId) {
        return productFeatureRepository.findByIds(productId, featureId);
    }
}
