package com.essenza.draco.modules.shipping_logistics.dispatch.application.services.tracking;



import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.shipping_logistics.dispatch.application.input.tracking.DeleteTrackingUseCase;
import com.essenza.draco.modules.shipping_logistics.dispatch.application.output.repository.TrackingRepository;

/** DeleteTrackingUseCase. */
@Service
public class DeleteTrackingService implements DeleteTrackingUseCase {

    private final TrackingRepository repository;

    public DeleteTrackingService(TrackingRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean deleteById(Long id) {
        return repository.deleteById(id);
    }
}
