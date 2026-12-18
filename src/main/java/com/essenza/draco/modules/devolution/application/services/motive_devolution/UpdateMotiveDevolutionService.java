package com.essenza.draco.modules.devolution.application.services.motive_devolution;

import com.essenza.draco.modules.devolution.application.input.motive_devolution.UpdateMotiveDevolutionUseCase;
import com.essenza.draco.modules.devolution.application.dto.motive_devolution.MotiveDevolutionDto;
import com.essenza.draco.modules.devolution.application.dto.motive_devolution.UpdateMotiveDevolutionDto;
import com.essenza.draco.modules.devolution.application.output.repository.MotiveDevolutionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UpdateMotiveDevolutionService implements UpdateMotiveDevolutionUseCase {

    private final MotiveDevolutionRepository repository;

    public UpdateMotiveDevolutionService(MotiveDevolutionRepository repository) {
        this.repository = repository;
    }

    @Override
    public MotiveDevolutionDto update(Long id, UpdateMotiveDevolutionDto input) {
        return repository.update(id, input);
    }
}
