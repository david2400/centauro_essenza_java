package com.essenza.draco.modules.devolution.application.services.return_method;

import com.essenza.draco.modules.devolution.application.input.return_method.UpdateReturnMethodUseCase;
import com.essenza.draco.modules.devolution.application.dto.return_method.ReturnMethodDto;
import com.essenza.draco.modules.devolution.application.dto.return_method.UpdateReturnMethodDto;
import com.essenza.draco.modules.devolution.application.output.repository.ReturnMethodRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UpdateReturnMethodService implements UpdateReturnMethodUseCase {

    private final ReturnMethodRepository repository;

    public UpdateReturnMethodService(ReturnMethodRepository repository) {
        this.repository = repository;
    }

    @Override
    public ReturnMethodDto update(Long id, UpdateReturnMethodDto input) {
        return repository.update(id, input);
    }
}
