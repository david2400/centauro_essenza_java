package com.essenza.draco.modules.shipping_logistics.product_distribution.application.services.carrier;

import com.essenza.draco.modules.shipping_logistics.product_distribution.application.dto.carrier.CarrierDto;
import com.essenza.draco.modules.shipping_logistics.product_distribution.application.dto.carrier.UpdateCarrierDto;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.shipping_logistics.product_distribution.application.input.carrier.UpdateCarrierUseCase;
import com.essenza.draco.modules.shipping_logistics.product_distribution.application.output.repository.CarrierRepository;

/** UpdateCarrierUseCase. */
@Service
public class UpdateCarrierService implements UpdateCarrierUseCase {

    private final CarrierRepository repository;

    public UpdateCarrierService(CarrierRepository repository) {
        this.repository = repository;
    }

    @Override
    public CarrierDto update(Long id, UpdateCarrierDto input) {
        return repository.update(id, input);
    }
}
