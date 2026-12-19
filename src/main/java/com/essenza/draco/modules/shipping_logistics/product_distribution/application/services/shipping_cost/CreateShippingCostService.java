package com.essenza.draco.modules.shipping_logistics.product_distribution.application.services.shipping_cost;

import com.essenza.draco.modules.shipping_logistics.product_distribution.application.dto.shipping_cost.CreateShippingCostDto;
import com.essenza.draco.modules.shipping_logistics.product_distribution.application.dto.shipping_cost.ShippingCostDto;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.shipping_logistics.product_distribution.application.input.shipping_cost.CreateShippingCostUseCase;
import com.essenza.draco.modules.shipping_logistics.product_distribution.application.output.repository.ShippingCostRepository;

/** CreateShippingCostUseCase. */
@Service
public class CreateShippingCostService implements CreateShippingCostUseCase {

    private final ShippingCostRepository repository;

    public CreateShippingCostService(ShippingCostRepository repository) {
        this.repository = repository;
    }

    @Override
    public ShippingCostDto create(CreateShippingCostDto input) {
        return repository.create(input);
    }
}
