package com.essenza.draco.modules.product_details.application.services.type_product_feature;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.product_details.application.dto.type_product_feature.CreateTypeProductFeatureDto;
import com.essenza.draco.modules.product_details.application.dto.type_product_feature.TypeProductFeatureDto;
import com.essenza.draco.modules.product_details.application.input.type_product_feature.CreateTypeProductFeatureUseCase;
import com.essenza.draco.modules.product_details.application.output.repository.TypeProductFeatureRepository;

/** CreateTypeProductFeatureUseCase. */
@Service
public class CreateTypeProductFeatureService implements CreateTypeProductFeatureUseCase {

    private final TypeProductFeatureRepository typeProductFeatureRepository;

    public CreateTypeProductFeatureService(TypeProductFeatureRepository typeProductFeatureRepository) {
        this.typeProductFeatureRepository = typeProductFeatureRepository;
    }

    @Override
    @Transactional
    public TypeProductFeatureDto create(CreateTypeProductFeatureDto input) {
        return typeProductFeatureRepository.create(input);
    }
}
