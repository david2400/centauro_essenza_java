package com.essenza.draco.modules.devolution.application.services.refund_method;

import com.essenza.draco.modules.devolution.application.input.refund_method.UpdateRefundMethodUseCase;
import com.essenza.draco.modules.devolution.application.dto.refund_method.RefundMethodDto;
import com.essenza.draco.modules.devolution.application.dto.refund_method.UpdateRefundMethodDto;
import com.essenza.draco.modules.devolution.application.output.repository.RefundMethodRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UpdateRefundMethodService implements UpdateRefundMethodUseCase {

    private final RefundMethodRepository repository;

    public UpdateRefundMethodService(RefundMethodRepository repository) {
        this.repository = repository;
    }

    @Override
    public RefundMethodDto update(Long id, UpdateRefundMethodDto input) {
        return repository.update(id, input);
    }
}
