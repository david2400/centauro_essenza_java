package com.essenza.draco.modules.shipping_logistics.product_distribution.application.services.shipping_cost;

import com.essenza.draco.modules.shipping_logistics.product_distribution.application.dto.shipping_cost.ShippingCostDto;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.shipping_logistics.product_distribution.application.input.shipping_cost.FindShippingCostsUseCase;
import com.essenza.draco.modules.shipping_logistics.product_distribution.application.output.repository.ShippingCostRepository;

/** FindShippingCostsUseCase. */
@Service
public class FindShippingCostsService implements FindShippingCostsUseCase {

    private final ShippingCostRepository repository;

    public FindShippingCostsService(ShippingCostRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShippingCostDto> findAll() {
        return repository.findAll();
    }
}
