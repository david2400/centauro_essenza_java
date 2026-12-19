package com.essenza.draco.modules.shipping_logistics.dispatch.application.services.tracking;

import com.essenza.draco.modules.shipping_logistics.dispatch.application.dto.tracking.TrackingDto;
import com.essenza.draco.modules.shipping_logistics.dispatch.application.dto.tracking.UpdateTrackingDto;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.shipping_logistics.dispatch.application.input.tracking.UpdateTrackingUseCase;
import com.essenza.draco.modules.shipping_logistics.dispatch.application.output.repository.TrackingRepository;

/** UpdateTrackingUseCase. */
@Service
public class UpdateTrackingService implements UpdateTrackingUseCase {

    private final TrackingRepository repository;

    public UpdateTrackingService(TrackingRepository repository) {
        this.repository = repository;
    }

    @Override
    public TrackingDto update(Long id, UpdateTrackingDto input) {
        return repository.update(id, input);
    }
}
