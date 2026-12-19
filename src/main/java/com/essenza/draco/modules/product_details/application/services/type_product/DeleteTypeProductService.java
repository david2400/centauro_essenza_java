package com.essenza.draco.modules.product_details.application.services.type_product;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import com.essenza.draco.modules.product_details.application.input.type_product.DeleteTypeProductUseCase;
import com.essenza.draco.modules.product_details.application.output.repository.TypeProductRepository;

/** DeleteTypeProductUseCase. */
@Service
public class DeleteTypeProductService implements DeleteTypeProductUseCase {

    private final TypeProductRepository typeProductRepository;

    public DeleteTypeProductService(TypeProductRepository typeProductRepository) {
        this.typeProductRepository = typeProductRepository;
    }

    @Override
    @Transactional
    public boolean deleteById(Long id) {
        return true;
    }
}
