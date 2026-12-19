package com.essenza.draco.modules.product_details.application.services.type_product;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.product_details.application.dto.type_product.TypeProductDto;
import com.essenza.draco.modules.product_details.application.dto.type_product.UpdateTypeProductDto;
import com.essenza.draco.modules.product_details.application.input.type_product.UpdateTypeProductUseCase;
import com.essenza.draco.modules.product_details.application.output.repository.TypeProductRepository;

/** UpdateTypeProductUseCase. */
@Service
public class UpdateTypeProductService implements UpdateTypeProductUseCase {

    private final TypeProductRepository typeProductRepository;

    public UpdateTypeProductService(TypeProductRepository typeProductRepository) {
        this.typeProductRepository = typeProductRepository;
    }

    @Override
    @Transactional
    public TypeProductDto update(Long id, UpdateTypeProductDto input) {
        return typeProductRepository.update(id, input);
    }
}
