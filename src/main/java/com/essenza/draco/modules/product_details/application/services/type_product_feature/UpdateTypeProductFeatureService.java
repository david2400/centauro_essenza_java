package com.essenza.draco.modules.product_details.application.services.type_product_feature;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.product_details.application.dto.type_product_feature.TypeProductFeatureDto;
import com.essenza.draco.modules.product_details.application.dto.type_product_feature.UpdateTypeProductFeatureDto;
import com.essenza.draco.modules.product_details.application.input.type_product_feature.UpdateTypeProductFeatureUseCase;
import com.essenza.draco.modules.product_details.application.output.repository.TypeProductFeatureRepository;

/** UpdateTypeProductFeatureUseCase. */
@Service
public class UpdateTypeProductFeatureService implements UpdateTypeProductFeatureUseCase {

    private final TypeProductFeatureRepository typeProductFeatureRepository;

    public UpdateTypeProductFeatureService(TypeProductFeatureRepository typeProductFeatureRepository) {
        this.typeProductFeatureRepository = typeProductFeatureRepository;
    }

    @Override
    @Transactional
    public TypeProductFeatureDto update(Long typeProductId, UpdateTypeProductFeatureDto input) {
        return typeProductFeatureRepository.update(typeProductId, input);
    }
}
