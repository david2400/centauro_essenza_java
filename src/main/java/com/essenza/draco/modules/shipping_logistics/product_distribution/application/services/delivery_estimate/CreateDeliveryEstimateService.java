package com.essenza.draco.modules.shipping_logistics.product_distribution.application.services.delivery_estimate;

import com.essenza.draco.modules.shipping_logistics.product_distribution.application.dto.delivery_estimate.CreateDeliveryEstimateDto;
import com.essenza.draco.modules.shipping_logistics.product_distribution.application.dto.delivery_estimate.DeliveryEstimateDto;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.shipping_logistics.product_distribution.application.input.delivery_estimate.CreateDeliveryEstimateUseCase;
import com.essenza.draco.modules.shipping_logistics.product_distribution.application.output.repository.DeliveryEstimateRepository;

/** CreateDeliveryEstimateUseCase. */
@Service
public class CreateDeliveryEstimateService implements CreateDeliveryEstimateUseCase {

    private final DeliveryEstimateRepository repository;

    public CreateDeliveryEstimateService(DeliveryEstimateRepository repository) {
        this.repository = repository;
    }

    @Override
    public DeliveryEstimateDto create(CreateDeliveryEstimateDto input) {
        return repository.create(input);
    }
}
