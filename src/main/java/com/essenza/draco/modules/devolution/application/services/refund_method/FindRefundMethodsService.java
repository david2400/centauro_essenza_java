package com.essenza.draco.modules.devolution.application.services.refund_method;

import com.essenza.draco.modules.devolution.application.input.refund_method.FindRefundMethodsUseCase;
import com.essenza.draco.modules.devolution.application.dto.refund_method.RefundMethodDto;
import com.essenza.draco.modules.devolution.application.output.repository.RefundMethodRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class FindRefundMethodsService implements FindRefundMethodsUseCase {

    private final RefundMethodRepository repository;

    public FindRefundMethodsService(RefundMethodRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<RefundMethodDto> findAll() {
        return repository.findAll();
    }
}
