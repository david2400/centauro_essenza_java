package com.essenza.draco.modules.shipping_logistics.dispatch.application.services.dispatch_product;

import com.essenza.draco.modules.shipping_logistics.dispatch.application.dto.dispatch_product.DispatchProductDto;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.shipping_logistics.dispatch.application.input.dispatch_product.FindDispatchProductByIdUseCase;
import com.essenza.draco.modules.shipping_logistics.dispatch.application.output.repository.DispatchProductRepository;

/** FindDispatchProductByIdUseCase. */
@Service
public class FindDispatchProductByIdService implements FindDispatchProductByIdUseCase {

    private final DispatchProductRepository repository;

    public FindDispatchProductByIdService(DispatchProductRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DispatchProductDto> findById(Long id) {
        return repository.findById(id);
    }
}
