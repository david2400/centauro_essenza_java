package com.essenza.draco.modules.devolution.application.services.refund_method;

import com.essenza.draco.modules.devolution.application.input.refund_method.DeleteRefundMethodUseCase;
import com.essenza.draco.modules.devolution.application.output.repository.RefundMethodRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class DeleteRefundMethodService implements DeleteRefundMethodUseCase {

    private final RefundMethodRepository repository;

    public DeleteRefundMethodService(RefundMethodRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean deleteById(Long id) {
        return repository.deleteById(id);
    }
}
