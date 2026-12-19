package com.essenza.draco.modules.shipping_logistics.product_distribution.application.services.carrier;

import com.essenza.draco.modules.shipping_logistics.product_distribution.application.dto.carrier.CarrierDto;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.shipping_logistics.product_distribution.application.input.carrier.FindCarrierByIdUseCase;
import com.essenza.draco.modules.shipping_logistics.product_distribution.application.output.repository.CarrierRepository;

/** FindCarrierByIdUseCase. */
@Service
public class FindCarrierByIdService implements FindCarrierByIdUseCase {

    private final CarrierRepository repository;

    public FindCarrierByIdService(CarrierRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CarrierDto> findById(Long id) {
        return repository.findById(id);
    }
}
