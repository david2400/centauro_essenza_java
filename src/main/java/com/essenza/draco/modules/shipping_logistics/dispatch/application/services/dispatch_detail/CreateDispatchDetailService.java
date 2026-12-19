package com.essenza.draco.modules.shipping_logistics.dispatch.application.services.dispatch_detail;

import com.essenza.draco.modules.shipping_logistics.dispatch.application.dto.dispatch_detail.CreateDispatchDetailDto;
import com.essenza.draco.modules.shipping_logistics.dispatch.application.dto.dispatch_detail.DispatchDetailDto;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.shipping_logistics.dispatch.application.input.dispatch_detail.CreateDispatchDetailUseCase;
import com.essenza.draco.modules.shipping_logistics.dispatch.application.output.repository.DispatchDetailRepository;

/** CreateDispatchDetailUseCase. */
@Service
public class CreateDispatchDetailService implements CreateDispatchDetailUseCase {

    private final DispatchDetailRepository repository;

    public CreateDispatchDetailService(DispatchDetailRepository repository) {
        this.repository = repository;
    }

    @Override
    public DispatchDetailDto create(CreateDispatchDetailDto input) {
        return repository.create(input);
    }
}
