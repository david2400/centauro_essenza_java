package com.essenza.draco.modules.product_details.application.services.feature;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.product_details.application.dto.feature.CreateFeatureDto;
import com.essenza.draco.modules.product_details.application.dto.feature.FeatureDto;
import com.essenza.draco.modules.product_details.application.input.feature.CreateFeatureUseCase;
import com.essenza.draco.modules.product_details.application.output.repository.FeatureRepository;

/** CreateFeatureUseCase. */
@Service
public class CreateFeatureService implements CreateFeatureUseCase {

    private final FeatureRepository featureRepository;

    public CreateFeatureService(FeatureRepository featureRepository) {
        this.featureRepository = featureRepository;
    }

    @Override
    @Transactional
    public FeatureDto create(CreateFeatureDto input) {
        return featureRepository.create(input);
    }
}
