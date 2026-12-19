package com.essenza.draco.modules.shipping_logistics.dispatch.application.services.dispatch_detail;

import com.essenza.draco.modules.shipping_logistics.dispatch.application.dto.dispatch_detail.DispatchDetailDto;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.shipping_logistics.dispatch.application.input.dispatch_detail.FindDispatchDetailsUseCase;
import com.essenza.draco.modules.shipping_logistics.dispatch.application.output.repository.DispatchDetailRepository;

/** FindDispatchDetailsUseCase. */
@Service
public class FindDispatchDetailsService implements FindDispatchDetailsUseCase {

    private final DispatchDetailRepository repository;

    public FindDispatchDetailsService(DispatchDetailRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DispatchDetailDto> findAll() {
        return repository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DispatchDetailDto> findByDispatchProductId(Long dispatchProductId) {
        return repository.findByDispatchProductId(dispatchProductId);
    }
}
