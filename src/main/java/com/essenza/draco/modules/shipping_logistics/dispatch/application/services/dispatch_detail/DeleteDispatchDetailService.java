package com.essenza.draco.modules.shipping_logistics.dispatch.application.services.dispatch_detail;



import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.shipping_logistics.dispatch.application.input.dispatch_detail.DeleteDispatchDetailUseCase;
import com.essenza.draco.modules.shipping_logistics.dispatch.application.output.repository.DispatchDetailRepository;

/** DeleteDispatchDetailUseCase. */
@Service
public class DeleteDispatchDetailService implements DeleteDispatchDetailUseCase {

    private final DispatchDetailRepository repository;

    public DeleteDispatchDetailService(DispatchDetailRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean deleteById(Long id) {
        return repository.deleteById(id);
    }
}
