package com.essenza.draco.modules.product_details.application.services.feature;

import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.product_details.application.dto.feature.FeatureDto;
import com.essenza.draco.modules.product_details.application.input.feature.FindFeatureByIdUseCase;
import com.essenza.draco.modules.product_details.application.output.repository.FeatureRepository;

/** FindFeatureByIdUseCase. */
@Service
public class FindFeatureByIdService implements FindFeatureByIdUseCase {

    private final FeatureRepository featureRepository;

    public FindFeatureByIdService(FeatureRepository featureRepository) {
        this.featureRepository = featureRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<FeatureDto> findById(Long id) {
        return featureRepository.findById(id);
    }
}
