package com.essenza.draco.modules.devolution.application.services.motive_devolution;

import com.essenza.draco.modules.devolution.application.input.motive_devolution.FindMotiveDevolutionByIdUseCase;
import com.essenza.draco.modules.devolution.application.dto.motive_devolution.MotiveDevolutionDto;
import com.essenza.draco.modules.devolution.application.output.repository.MotiveDevolutionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class FindMotiveDevolutionByIdService implements FindMotiveDevolutionByIdUseCase {

    private final MotiveDevolutionRepository repository;

    public FindMotiveDevolutionByIdService(MotiveDevolutionRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<MotiveDevolutionDto> findById(Long id) {
        return repository.findById(id);
    }
}
