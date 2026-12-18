package com.essenza.draco.modules.devolution.application.services.evidence;

import com.essenza.draco.modules.devolution.application.input.evidence.UpdateEvidenceUseCase;
import com.essenza.draco.modules.devolution.application.dto.evidence.EvidenceDto;
import com.essenza.draco.modules.devolution.application.dto.evidence.UpdateEvidenceDto;
import com.essenza.draco.modules.devolution.application.output.repository.EvidenceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UpdateEvidenceService implements UpdateEvidenceUseCase {

    private final EvidenceRepository repository;

    public UpdateEvidenceService(EvidenceRepository repository) {
        this.repository = repository;
    }

    @Override
    public EvidenceDto update(Long id, UpdateEvidenceDto input) {
        return repository.update(id, input);
    }
}
