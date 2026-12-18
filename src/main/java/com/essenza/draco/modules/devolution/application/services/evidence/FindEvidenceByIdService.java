package com.essenza.draco.modules.devolution.application.services.evidence;

import com.essenza.draco.modules.devolution.application.input.evidence.FindEvidenceByIdUseCase;
import com.essenza.draco.modules.devolution.application.dto.evidence.EvidenceDto;
import com.essenza.draco.modules.devolution.application.output.repository.EvidenceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class FindEvidenceByIdService implements FindEvidenceByIdUseCase {

    private final EvidenceRepository repository;

    public FindEvidenceByIdService(EvidenceRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<EvidenceDto> findById(Long id) {
        return repository.findById(id);
    }
}
