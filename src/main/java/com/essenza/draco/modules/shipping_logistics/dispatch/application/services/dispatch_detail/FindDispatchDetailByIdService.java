package com.essenza.draco.modules.shipping_logistics.dispatch.application.services.dispatch_detail;

import com.essenza.draco.modules.shipping_logistics.dispatch.application.dto.dispatch_detail.DispatchDetailDto;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.shipping_logistics.dispatch.application.input.dispatch_detail.FindDispatchDetailByIdUseCase;
import com.essenza.draco.modules.shipping_logistics.dispatch.application.output.repository.DispatchDetailRepository;

/** FindDispatchDetailByIdUseCase. */
@Service
public class FindDispatchDetailByIdService implements FindDispatchDetailByIdUseCase {

    private final DispatchDetailRepository repository;

    public FindDispatchDetailByIdService(DispatchDetailRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DispatchDetailDto> findById(Long id) {
        return repository.findById(id);
    }
}
