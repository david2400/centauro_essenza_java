package com.essenza.draco.modules.devolution.application.services.return_method;

import com.essenza.draco.modules.devolution.application.input.return_method.FindReturnMethodByIdUseCase;
import com.essenza.draco.modules.devolution.application.dto.return_method.ReturnMethodDto;
import com.essenza.draco.modules.devolution.application.output.repository.ReturnMethodRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class FindReturnMethodByIdService implements FindReturnMethodByIdUseCase {

    private final ReturnMethodRepository repository;

    public FindReturnMethodByIdService(ReturnMethodRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<ReturnMethodDto> findById(Long id) {
        return repository.findById(id);
    }
}
