package com.essenza.draco.modules.devolution.application.services.refund_method;

import com.essenza.draco.modules.devolution.application.input.refund_method.CreateRefundMethodUseCase;
import com.essenza.draco.modules.devolution.application.dto.refund_method.CreateRefundMethodDto;
import com.essenza.draco.modules.devolution.application.dto.refund_method.RefundMethodDto;
import com.essenza.draco.modules.devolution.application.output.repository.RefundMethodRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CreateRefundMethodService implements CreateRefundMethodUseCase {

    private final RefundMethodRepository repository;

    public CreateRefundMethodService(RefundMethodRepository repository) {
        this.repository = repository;
    }

    @Override
    public RefundMethodDto create(CreateRefundMethodDto input) {
        return repository.create(input);
    }
}
