package com.essenza.draco.modules.devolution.application.services.motive_devolution;

import com.essenza.draco.modules.devolution.application.input.motive_devolution.FindMotiveDevolutionsUseCase;
import com.essenza.draco.modules.devolution.application.dto.motive_devolution.MotiveDevolutionDto;
import com.essenza.draco.modules.devolution.application.output.repository.MotiveDevolutionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class FindMotiveDevolutionsService implements FindMotiveDevolutionsUseCase {

    private final MotiveDevolutionRepository repository;

    public FindMotiveDevolutionsService(MotiveDevolutionRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<MotiveDevolutionDto> findAll() {
        return repository.findAll();
    }
}
