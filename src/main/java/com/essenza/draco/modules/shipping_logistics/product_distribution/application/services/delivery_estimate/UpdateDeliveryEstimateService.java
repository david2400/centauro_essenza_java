package com.essenza.draco.modules.shipping_logistics.product_distribution.application.services.delivery_estimate;

import com.essenza.draco.modules.shipping_logistics.product_distribution.application.dto.delivery_estimate.DeliveryEstimateDto;
import com.essenza.draco.modules.shipping_logistics.product_distribution.application.dto.delivery_estimate.UpdateDeliveryEstimateDto;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.shipping_logistics.product_distribution.application.input.delivery_estimate.UpdateDeliveryEstimateUseCase;
import com.essenza.draco.modules.shipping_logistics.product_distribution.application.output.repository.DeliveryEstimateRepository;

/** UpdateDeliveryEstimateUseCase. */
@Service
public class UpdateDeliveryEstimateService implements UpdateDeliveryEstimateUseCase {

    private final DeliveryEstimateRepository repository;

    public UpdateDeliveryEstimateService(DeliveryEstimateRepository repository) {
        this.repository = repository;
    }

    @Override
    public DeliveryEstimateDto update(Long id, UpdateDeliveryEstimateDto input) {
        return repository.update(id, input);
    }
}
