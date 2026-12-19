package com.essenza.draco.modules.product_details.application.services.type_product;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.product_details.application.dto.type_product.CreateTypeProductDto;
import com.essenza.draco.modules.product_details.application.dto.type_product.TypeProductDto;
import com.essenza.draco.modules.product_details.application.input.type_product.CreateTypeProductUseCase;
import com.essenza.draco.modules.product_details.application.output.repository.TypeProductRepository;

/** CreateTypeProductUseCase. */
@Service
public class CreateTypeProductService implements CreateTypeProductUseCase {

    private final TypeProductRepository typeProductRepository;

    public CreateTypeProductService(TypeProductRepository typeProductRepository) {
        this.typeProductRepository = typeProductRepository;
    }

    @Override
    @Transactional
    public TypeProductDto create(CreateTypeProductDto input) {
        return typeProductRepository.create(input);
    }
}
