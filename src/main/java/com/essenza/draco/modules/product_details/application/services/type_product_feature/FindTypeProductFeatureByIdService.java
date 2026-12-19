package com.essenza.draco.modules.product_details.application.services.type_product_feature;

import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.product_details.application.dto.type_product_feature.TypeProductFeatureDto;
import com.essenza.draco.modules.product_details.application.input.type_product_feature.FindTypeProductFeatureByIdUseCase;
import com.essenza.draco.modules.product_details.application.output.repository.TypeProductFeatureRepository;

/** FindTypeProductFeatureByIdUseCase. */
@Service
public class FindTypeProductFeatureByIdService implements FindTypeProductFeatureByIdUseCase {

    private final TypeProductFeatureRepository typeProductFeatureRepository;

    public FindTypeProductFeatureByIdService(TypeProductFeatureRepository typeProductFeatureRepository) {
        this.typeProductFeatureRepository = typeProductFeatureRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TypeProductFeatureDto> findByTypeProductId(Long typeProductId) {
        return typeProductFeatureRepository.findByTypeProductId(typeProductId);
    }
}
