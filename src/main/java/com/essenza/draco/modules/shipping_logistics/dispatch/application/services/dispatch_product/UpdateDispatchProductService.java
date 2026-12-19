package com.essenza.draco.modules.shipping_logistics.dispatch.application.services.dispatch_product;

import com.essenza.draco.modules.shipping_logistics.dispatch.application.dto.dispatch_product.DispatchProductDto;
import com.essenza.draco.modules.shipping_logistics.dispatch.application.dto.dispatch_product.UpdateDispatchProductDto;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.shipping_logistics.dispatch.application.input.dispatch_product.UpdateDispatchProductUseCase;
import com.essenza.draco.modules.shipping_logistics.dispatch.application.output.repository.DispatchProductRepository;

/** UpdateDispatchProductUseCase. */
@Service
public class UpdateDispatchProductService implements UpdateDispatchProductUseCase {

    private final DispatchProductRepository repository;

    public UpdateDispatchProductService(DispatchProductRepository repository) {
        this.repository = repository;
    }

    @Override
    public DispatchProductDto update(Long id, UpdateDispatchProductDto input) {
        return repository.update(id, input);
    }
}
