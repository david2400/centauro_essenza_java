package com.essenza.draco.modules.devolution.application.services.evidence;

import com.essenza.draco.modules.devolution.application.input.evidence.FindEvidencesUseCase;
import com.essenza.draco.modules.devolution.application.dto.evidence.EvidenceDto;
import com.essenza.draco.modules.devolution.application.output.repository.EvidenceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class FindEvidencesService implements FindEvidencesUseCase {

    private final EvidenceRepository repository;

    public FindEvidencesService(EvidenceRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<EvidenceDto> findAll() {
        return repository.findAll();
    }

    @Override
    public List<EvidenceDto> findByOrderDevolutionId(Long orderDevolutionId) {
        return repository.findByOrderDevolutionId(orderDevolutionId);
    }
}
