package com.essenza.draco.modules.devolution.application.services.return_method;

import com.essenza.draco.modules.devolution.application.input.return_method.DeleteReturnMethodUseCase;
import com.essenza.draco.modules.devolution.application.output.repository.ReturnMethodRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class DeleteReturnMethodService implements DeleteReturnMethodUseCase {

    private final ReturnMethodRepository repository;

    public DeleteReturnMethodService(ReturnMethodRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean deleteById(Long id) {
        return repository.deleteById(id);
    }
}
