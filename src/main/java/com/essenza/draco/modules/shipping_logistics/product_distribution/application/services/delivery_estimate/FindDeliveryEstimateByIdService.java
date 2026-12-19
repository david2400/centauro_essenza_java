package com.essenza.draco.modules.shipping_logistics.product_distribution.application.services.delivery_estimate;

import com.essenza.draco.modules.shipping_logistics.product_distribution.application.dto.delivery_estimate.DeliveryEstimateDto;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.shipping_logistics.product_distribution.application.input.delivery_estimate.FindDeliveryEstimateByIdUseCase;
import com.essenza.draco.modules.shipping_logistics.product_distribution.application.output.repository.DeliveryEstimateRepository;

/** FindDeliveryEstimateByIdUseCase. */
@Service
public class FindDeliveryEstimateByIdService implements FindDeliveryEstimateByIdUseCase {

    private final DeliveryEstimateRepository repository;

    public FindDeliveryEstimateByIdService(DeliveryEstimateRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DeliveryEstimateDto> findById(Long id) {
        return repository.findById(id);
    }
}
