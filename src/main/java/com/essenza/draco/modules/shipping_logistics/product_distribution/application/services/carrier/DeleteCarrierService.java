package com.essenza.draco.modules.shipping_logistics.product_distribution.application.services.carrier;



import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.shipping_logistics.product_distribution.application.input.carrier.DeleteCarrierUseCase;
import com.essenza.draco.modules.shipping_logistics.product_distribution.application.output.repository.CarrierRepository;

/** DeleteCarrierUseCase. */
@Service
public class DeleteCarrierService implements DeleteCarrierUseCase {

    private final CarrierRepository repository;

    public DeleteCarrierService(CarrierRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean deleteById(Long id) {
        return repository.deleteById(id);
    }
}
