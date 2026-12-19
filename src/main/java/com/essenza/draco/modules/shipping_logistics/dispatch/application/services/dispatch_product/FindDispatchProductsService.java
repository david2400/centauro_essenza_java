package com.essenza.draco.modules.shipping_logistics.dispatch.application.services.dispatch_product;

import com.essenza.draco.modules.shipping_logistics.dispatch.application.dto.dispatch_product.DispatchProductDto;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.shipping_logistics.dispatch.application.input.dispatch_product.FindDispatchProductsUseCase;
import com.essenza.draco.modules.shipping_logistics.dispatch.application.output.repository.DispatchProductRepository;

/** FindDispatchProductsUseCase. */
@Service
public class FindDispatchProductsService implements FindDispatchProductsUseCase {

    private final DispatchProductRepository repository;

    public FindDispatchProductsService(DispatchProductRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DispatchProductDto> findAll() {
        return repository.findAll();
    }
}
