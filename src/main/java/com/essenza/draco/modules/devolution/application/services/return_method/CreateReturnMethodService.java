package com.essenza.draco.modules.devolution.application.services.return_method;

import com.essenza.draco.modules.devolution.application.input.return_method.CreateReturnMethodUseCase;
import com.essenza.draco.modules.devolution.application.dto.return_method.CreateReturnMethodDto;
import com.essenza.draco.modules.devolution.application.dto.return_method.ReturnMethodDto;
import com.essenza.draco.modules.devolution.application.output.repository.ReturnMethodRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CreateReturnMethodService implements CreateReturnMethodUseCase {

    private final ReturnMethodRepository repository;

    public CreateReturnMethodService(ReturnMethodRepository repository) {
        this.repository = repository;
    }

    @Override
    public ReturnMethodDto create(CreateReturnMethodDto input) {
        return repository.create(input);
    }
}
