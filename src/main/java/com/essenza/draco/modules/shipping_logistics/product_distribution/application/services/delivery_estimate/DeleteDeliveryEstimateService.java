package com.essenza.draco.modules.shipping_logistics.product_distribution.application.services.delivery_estimate;



import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.shipping_logistics.product_distribution.application.input.delivery_estimate.DeleteDeliveryEstimateUseCase;
import com.essenza.draco.modules.shipping_logistics.product_distribution.application.output.repository.DeliveryEstimateRepository;

/** DeleteDeliveryEstimateUseCase. */
@Service
public class DeleteDeliveryEstimateService implements DeleteDeliveryEstimateUseCase {

    private final DeliveryEstimateRepository repository;

    public DeleteDeliveryEstimateService(DeliveryEstimateRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean deleteById(Long id) {
        return repository.deleteById(id);
    }
}
