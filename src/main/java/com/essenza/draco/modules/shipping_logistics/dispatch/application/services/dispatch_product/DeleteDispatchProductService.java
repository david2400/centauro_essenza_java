package com.essenza.draco.modules.shipping_logistics.dispatch.application.services.dispatch_product;



import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.shipping_logistics.dispatch.application.input.dispatch_product.DeleteDispatchProductUseCase;
import com.essenza.draco.modules.shipping_logistics.dispatch.application.output.repository.DispatchProductRepository;

/** DeleteDispatchProductUseCase. */
@Service
public class DeleteDispatchProductService implements DeleteDispatchProductUseCase {

    private final DispatchProductRepository repository;

    public DeleteDispatchProductService(DispatchProductRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean deleteById(Long id) {
        return repository.deleteById(id);
    }
}
