package com.essenza.draco.modules.shipping_logistics.product_distribution.application.services.carrier;

import com.essenza.draco.modules.shipping_logistics.product_distribution.application.dto.carrier.CarrierDto;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.shipping_logistics.product_distribution.application.input.carrier.FindCarriersUseCase;
import com.essenza.draco.modules.shipping_logistics.product_distribution.application.output.repository.CarrierRepository;

/** FindCarriersUseCase. */
@Service
public class FindCarriersService implements FindCarriersUseCase {

    private final CarrierRepository repository;

    public FindCarriersService(CarrierRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CarrierDto> findAll() {
        return repository.findAll();
    }
}
