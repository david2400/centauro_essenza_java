package com.essenza.draco.modules.shipping_logistics.dispatch.application.services.dispatch_detail;

import com.essenza.draco.modules.shipping_logistics.dispatch.application.dto.dispatch_detail.DispatchDetailDto;
import com.essenza.draco.modules.shipping_logistics.dispatch.application.dto.dispatch_detail.UpdateDispatchDetailDto;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.shipping_logistics.dispatch.application.input.dispatch_detail.UpdateDispatchDetailUseCase;
import com.essenza.draco.modules.shipping_logistics.dispatch.application.output.repository.DispatchDetailRepository;

/** UpdateDispatchDetailUseCase. */
@Service
public class UpdateDispatchDetailService implements UpdateDispatchDetailUseCase {

    private final DispatchDetailRepository repository;

    public UpdateDispatchDetailService(DispatchDetailRepository repository) {
        this.repository = repository;
    }

    @Override
    public DispatchDetailDto update(Long id, UpdateDispatchDetailDto input) {
        return repository.update(id, input);
    }
}
