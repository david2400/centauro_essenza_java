package com.essenza.draco.modules.shipping_logistics.dispatch.application.services.tracking;

import com.essenza.draco.modules.shipping_logistics.dispatch.application.dto.tracking.TrackingDto;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.shipping_logistics.dispatch.application.input.tracking.FindTrackingsUseCase;
import com.essenza.draco.modules.shipping_logistics.dispatch.application.output.repository.TrackingRepository;

/** FindTrackingsUseCase. */
@Service
public class FindTrackingsService implements FindTrackingsUseCase {

    private final TrackingRepository repository;

    public FindTrackingsService(TrackingRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrackingDto> findAll() {
        return repository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrackingDto> findByDispatchProductId(Long dispatchProductId) {
        return repository.findByDispatchProductId(dispatchProductId);
    }
}
