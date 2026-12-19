package com.essenza.draco.modules.shipping_logistics.dispatch.application.services.tracking;

import com.essenza.draco.modules.shipping_logistics.dispatch.application.dto.tracking.CreateTrackingDto;
import com.essenza.draco.modules.shipping_logistics.dispatch.application.dto.tracking.TrackingDto;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.shipping_logistics.dispatch.application.input.tracking.CreateTrackingUseCase;
import com.essenza.draco.modules.shipping_logistics.dispatch.application.output.repository.TrackingRepository;

/** CreateTrackingUseCase. */
@Service
public class CreateTrackingService implements CreateTrackingUseCase {

    private final TrackingRepository repository;

    public CreateTrackingService(TrackingRepository repository) {
        this.repository = repository;
    }

    @Override
    public TrackingDto create(CreateTrackingDto input) {
        return repository.create(input);
    }
}
