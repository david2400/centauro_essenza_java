package com.essenza.draco.modules.devolution.application.services.evidence;

import com.essenza.draco.modules.devolution.application.input.evidence.CreateEvidenceUseCase;
import com.essenza.draco.modules.devolution.application.dto.evidence.CreateEvidenceDto;
import com.essenza.draco.modules.devolution.application.dto.evidence.EvidenceDto;
import com.essenza.draco.modules.devolution.application.output.repository.EvidenceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CreateEvidenceService implements CreateEvidenceUseCase {

    private final EvidenceRepository repository;

    public CreateEvidenceService(EvidenceRepository repository) {
        this.repository = repository;
    }

    @Override
    public EvidenceDto create(CreateEvidenceDto input) {
        return repository.create(input);
    }
}
