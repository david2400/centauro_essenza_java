package com.essenza.draco.modules.product_details.application.services.type_product;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.product_details.application.dto.type_product.TypeProductDto;
import com.essenza.draco.modules.product_details.application.input.type_product.FindTypeProductsUseCase;
import com.essenza.draco.modules.product_details.application.output.repository.TypeProductRepository;

/** FindTypeProductsUseCase. */
@Service
public class FindTypeProductsService implements FindTypeProductsUseCase {

    private final TypeProductRepository typeProductRepository;

    public FindTypeProductsService(TypeProductRepository typeProductRepository) {
        this.typeProductRepository = typeProductRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TypeProductDto> findAll() {
        return typeProductRepository.findAll();
    }
}
