package com.essenza.draco.modules.devolution.application.services.motive_devolution;

import com.essenza.draco.modules.devolution.application.input.motive_devolution.DeleteMotiveDevolutionUseCase;
import com.essenza.draco.modules.devolution.application.output.repository.MotiveDevolutionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class DeleteMotiveDevolutionService implements DeleteMotiveDevolutionUseCase {

    private final MotiveDevolutionRepository repository;

    public DeleteMotiveDevolutionService(MotiveDevolutionRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean deleteById(Long id) {
        return repository.deleteById(id);
    }
}
