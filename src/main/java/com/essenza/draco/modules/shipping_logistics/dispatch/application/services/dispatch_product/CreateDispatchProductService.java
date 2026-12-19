package com.essenza.draco.modules.shipping_logistics.dispatch.application.services.dispatch_product;

import com.essenza.draco.modules.shipping_logistics.dispatch.application.dto.dispatch_product.CreateDispatchProductDto;
import com.essenza.draco.modules.shipping_logistics.dispatch.application.dto.dispatch_product.DispatchProductDto;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.shipping_logistics.dispatch.application.input.dispatch_product.CreateDispatchProductUseCase;
import com.essenza.draco.modules.shipping_logistics.dispatch.application.output.repository.DispatchProductRepository;

/** CreateDispatchProductUseCase. */
@Service
public class CreateDispatchProductService implements CreateDispatchProductUseCase {

    private final DispatchProductRepository repository;

    public CreateDispatchProductService(DispatchProductRepository repository) {
        this.repository = repository;
    }

    @Override
    public DispatchProductDto create(CreateDispatchProductDto input) {
        return repository.create(input);
    }
}
