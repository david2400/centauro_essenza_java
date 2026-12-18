package com.essenza.draco.modules.devolution.application.services.return_method;

import com.essenza.draco.modules.devolution.application.input.return_method.FindReturnMethodsUseCase;
import com.essenza.draco.modules.devolution.application.dto.return_method.ReturnMethodDto;
import com.essenza.draco.modules.devolution.application.output.repository.ReturnMethodRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class FindReturnMethodsService implements FindReturnMethodsUseCase {

    private final ReturnMethodRepository repository;

    public FindReturnMethodsService(ReturnMethodRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<ReturnMethodDto> findAll() {
        return repository.findAll();
    }
}
