package com.essenza.draco.modules.devolution.application.services.refund_method;

import com.essenza.draco.modules.devolution.application.input.refund_method.FindRefundMethodByIdUseCase;
import com.essenza.draco.modules.devolution.application.dto.refund_method.RefundMethodDto;
import com.essenza.draco.modules.devolution.application.output.repository.RefundMethodRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class FindRefundMethodByIdService implements FindRefundMethodByIdUseCase {

    private final RefundMethodRepository repository;

    public FindRefundMethodByIdService(RefundMethodRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<RefundMethodDto> findById(Long id) {
        return repository.findById(id);
    }
}
