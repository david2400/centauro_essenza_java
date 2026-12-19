package com.essenza.draco.modules.product_details.application.services.type_product;

import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.product_details.application.dto.type_product.TypeProductDto;
import com.essenza.draco.modules.product_details.application.input.type_product.FindTypeProductByIdUseCase;
import com.essenza.draco.modules.product_details.application.output.repository.TypeProductRepository;

/** FindTypeProductByIdUseCase. */
@Service
public class FindTypeProductByIdService implements FindTypeProductByIdUseCase {

    private final TypeProductRepository typeProductRepository;

    public FindTypeProductByIdService(TypeProductRepository typeProductRepository) {
        this.typeProductRepository = typeProductRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TypeProductDto> findById(Long id) {
        return typeProductRepository.findById(id);
    }
}
