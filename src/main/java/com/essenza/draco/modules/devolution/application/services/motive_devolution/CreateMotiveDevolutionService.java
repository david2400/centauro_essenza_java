package com.essenza.draco.modules.devolution.application.services.motive_devolution;

import com.essenza.draco.modules.devolution.application.input.motive_devolution.CreateMotiveDevolutionUseCase;
import com.essenza.draco.modules.devolution.application.dto.motive_devolution.CreateMotiveDevolutionDto;
import com.essenza.draco.modules.devolution.application.dto.motive_devolution.MotiveDevolutionDto;
import com.essenza.draco.modules.devolution.application.output.repository.MotiveDevolutionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CreateMotiveDevolutionService implements CreateMotiveDevolutionUseCase {

    private final MotiveDevolutionRepository repository;

    public CreateMotiveDevolutionService(MotiveDevolutionRepository repository) {
        this.repository = repository;
    }

    @Override
    public MotiveDevolutionDto create(CreateMotiveDevolutionDto input) {
        return repository.create(input);
    }
}
