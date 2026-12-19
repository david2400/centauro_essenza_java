package com.essenza.draco.modules.product_details.application.services.feature;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import com.essenza.draco.modules.product_details.application.input.feature.DeleteFeatureUseCase;
import com.essenza.draco.modules.product_details.application.output.repository.FeatureRepository;

/** DeleteFeatureUseCase. */
@Service
public class DeleteFeatureService implements DeleteFeatureUseCase {

    private final FeatureRepository featureRepository;

    public DeleteFeatureService(FeatureRepository featureRepository) {
        this.featureRepository = featureRepository;
    }

    @Override
    @Transactional
    public boolean deleteById(Long id) {
        return true;
    }
}
