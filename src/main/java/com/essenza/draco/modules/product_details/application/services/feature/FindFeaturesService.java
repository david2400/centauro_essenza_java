package com.essenza.draco.modules.product_details.application.services.feature;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.product_details.application.dto.feature.FeatureDto;
import com.essenza.draco.modules.product_details.application.input.feature.FindFeaturesUseCase;
import com.essenza.draco.modules.product_details.application.output.repository.FeatureRepository;

/** FindFeaturesUseCase. */
@Service
public class FindFeaturesService implements FindFeaturesUseCase {

    private final FeatureRepository featureRepository;

    public FindFeaturesService(FeatureRepository featureRepository) {
        this.featureRepository = featureRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<FeatureDto> findAll() {
        return featureRepository.findAll();
    }
}
