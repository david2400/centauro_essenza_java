package com.essenza.draco.modules.product_details.application.services.type_product_feature;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.product_details.application.dto.type_product_feature.TypeProductFeatureDto;
import com.essenza.draco.modules.product_details.application.input.type_product_feature.FindTypeProductFeaturesUseCase;
import com.essenza.draco.modules.product_details.application.output.repository.TypeProductFeatureRepository;

/** FindTypeProductFeaturesUseCase. */
@Service
public class FindTypeProductFeaturesService implements FindTypeProductFeaturesUseCase {

    private final TypeProductFeatureRepository typeProductFeatureRepository;

    public FindTypeProductFeaturesService(TypeProductFeatureRepository typeProductFeatureRepository) {
        this.typeProductFeatureRepository = typeProductFeatureRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TypeProductFeatureDto> findAll() {
        return typeProductFeatureRepository.findAll();
    }
}
