package com.essenza.draco.modules.shipping_logistics.product_distribution.application.services.shipping_cost;

import com.essenza.draco.modules.shipping_logistics.product_distribution.application.dto.shipping_cost.ShippingCostDto;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.shipping_logistics.product_distribution.application.input.shipping_cost.FindShippingCostByIdUseCase;
import com.essenza.draco.modules.shipping_logistics.product_distribution.application.output.repository.ShippingCostRepository;

/** FindShippingCostByIdUseCase. */
@Service
public class FindShippingCostByIdService implements FindShippingCostByIdUseCase {

    private final ShippingCostRepository repository;

    public FindShippingCostByIdService(ShippingCostRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ShippingCostDto> findById(Long id) {
        return repository.findById(id);
    }
}
