package com.essenza.draco.modules.product_details.application.services.type_product_feature;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import com.essenza.draco.modules.product_details.application.input.type_product_feature.DeleteTypeProductFeatureUseCase;
import com.essenza.draco.modules.product_details.application.output.repository.TypeProductFeatureRepository;

/** DeleteTypeProductFeatureUseCase. */
@Service
public class DeleteTypeProductFeatureService implements DeleteTypeProductFeatureUseCase {

    private final TypeProductFeatureRepository typeProductFeatureRepository;

    public DeleteTypeProductFeatureService(TypeProductFeatureRepository typeProductFeatureRepository) {
        this.typeProductFeatureRepository = typeProductFeatureRepository;
    }

    @Override
    @Transactional
    public boolean deleteByTypeProductId(Long typeProductId) {
        return typeProductFeatureRepository.deleteByTypeProductId(typeProductId);
    }
}
