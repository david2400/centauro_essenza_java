package com.essenza.draco.modules.product_details.application.services.feature;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.product_details.application.dto.feature.FeatureDto;
import com.essenza.draco.modules.product_details.application.dto.feature.UpdateFeatureDto;
import com.essenza.draco.modules.product_details.application.input.feature.UpdateFeatureUseCase;
import com.essenza.draco.modules.product_details.application.output.repository.FeatureRepository;

/** UpdateFeatureUseCase. */
@Service
public class UpdateFeatureService implements UpdateFeatureUseCase {

    private final FeatureRepository featureRepository;

    public UpdateFeatureService(FeatureRepository featureRepository) {
        this.featureRepository = featureRepository;
    }

    @Override
    @Transactional
    public FeatureDto update(Long id, UpdateFeatureDto input) {
        return featureRepository.update(id, input);
    }
}
