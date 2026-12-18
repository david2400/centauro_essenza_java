package com.essenza.draco.modules.devolution.application.services.evidence;

import com.essenza.draco.modules.devolution.application.input.evidence.DeleteEvidenceUseCase;
import com.essenza.draco.modules.devolution.application.output.repository.EvidenceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class DeleteEvidenceService implements DeleteEvidenceUseCase {

    private final EvidenceRepository repository;

    public DeleteEvidenceService(EvidenceRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean deleteById(Long id) {
        return repository.deleteById(id);
    }
}
