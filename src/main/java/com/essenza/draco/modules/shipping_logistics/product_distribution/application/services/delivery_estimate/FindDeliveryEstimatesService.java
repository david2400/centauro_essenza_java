package com.essenza.draco.modules.shipping_logistics.product_distribution.application.services.delivery_estimate;

import com.essenza.draco.modules.shipping_logistics.product_distribution.application.dto.delivery_estimate.DeliveryEstimateDto;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.shipping_logistics.product_distribution.application.input.delivery_estimate.FindDeliveryEstimatesUseCase;
import com.essenza.draco.modules.shipping_logistics.product_distribution.application.output.repository.DeliveryEstimateRepository;

/** FindDeliveryEstimatesUseCase. */
@Service
public class FindDeliveryEstimatesService implements FindDeliveryEstimatesUseCase {

    private final DeliveryEstimateRepository repository;

    public FindDeliveryEstimatesService(DeliveryEstimateRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeliveryEstimateDto> findAll() {
        return repository.findAll();
    }
}
