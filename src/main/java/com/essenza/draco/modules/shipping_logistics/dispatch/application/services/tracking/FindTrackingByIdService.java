package com.essenza.draco.modules.shipping_logistics.dispatch.application.services.tracking;

import com.essenza.draco.modules.shipping_logistics.dispatch.application.dto.tracking.TrackingDto;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.shipping_logistics.dispatch.application.input.tracking.FindTrackingByIdUseCase;
import com.essenza.draco.modules.shipping_logistics.dispatch.application.output.repository.TrackingRepository;

/** FindTrackingByIdUseCase. */
@Service
public class FindTrackingByIdService implements FindTrackingByIdUseCase {

    private final TrackingRepository repository;

    public FindTrackingByIdService(TrackingRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TrackingDto> findById(Long id) {
        return repository.findById(id);
    }
}
