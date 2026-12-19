package com.essenza.draco.modules.shipping_logistics.product_distribution.application.services.shipping_cost;

import com.essenza.draco.modules.shipping_logistics.product_distribution.application.dto.shipping_cost.ShippingCostDto;
import com.essenza.draco.modules.shipping_logistics.product_distribution.application.dto.shipping_cost.UpdateShippingCostDto;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.shipping_logistics.product_distribution.application.input.shipping_cost.UpdateShippingCostUseCase;
import com.essenza.draco.modules.shipping_logistics.product_distribution.application.output.repository.ShippingCostRepository;

/** UpdateShippingCostUseCase. */
@Service
public class UpdateShippingCostService implements UpdateShippingCostUseCase {

    private final ShippingCostRepository repository;

    public UpdateShippingCostService(ShippingCostRepository repository) {
        this.repository = repository;
    }

    @Override
    public ShippingCostDto update(Long id, UpdateShippingCostDto input) {
        return repository.update(id, input);
    }
}
