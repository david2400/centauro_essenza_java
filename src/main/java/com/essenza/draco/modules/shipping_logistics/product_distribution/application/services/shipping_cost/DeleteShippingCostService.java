package com.essenza.draco.modules.shipping_logistics.product_distribution.application.services.shipping_cost;



import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.shipping_logistics.product_distribution.application.input.shipping_cost.DeleteShippingCostUseCase;
import com.essenza.draco.modules.shipping_logistics.product_distribution.application.output.repository.ShippingCostRepository;

/** DeleteShippingCostUseCase. */
@Service
public class DeleteShippingCostService implements DeleteShippingCostUseCase {

    private final ShippingCostRepository repository;

    public DeleteShippingCostService(ShippingCostRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean deleteById(Long id) {
        return repository.deleteById(id);
    }
}
