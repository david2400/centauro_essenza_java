package com.essenza.draco.modules.shipping_logistics.product_distribution.application.services.carrier;

import com.essenza.draco.modules.shipping_logistics.product_distribution.application.dto.carrier.CarrierDto;
import com.essenza.draco.modules.shipping_logistics.product_distribution.application.dto.carrier.CreateCarrierDto;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.shipping_logistics.product_distribution.application.input.carrier.CreateCarrierUseCase;
import com.essenza.draco.modules.shipping_logistics.product_distribution.application.output.repository.CarrierRepository;

/** CreateCarrierUseCase. */
@Service
public class CreateCarrierService implements CreateCarrierUseCase {

    private final CarrierRepository repository;

    public CreateCarrierService(CarrierRepository repository) {
        this.repository = repository;
    }

    @Override
    public CarrierDto create(CreateCarrierDto input) {
        return repository.create(input);
    }
}
