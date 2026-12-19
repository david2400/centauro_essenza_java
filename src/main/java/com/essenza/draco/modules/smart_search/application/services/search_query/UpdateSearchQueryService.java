package com.essenza.draco.modules.smart_search.application.services.search_query;

import com.essenza.draco.modules.smart_search.application.dto.search_query.UpdateSearchQueryDto;
import com.essenza.draco.modules.smart_search.application.dto.search_query.SearchQueryDto;
import com.essenza.draco.shared.exceptions.NotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.smart_search.application.input.search_query.UpdateSearchQueryUseCase;
import com.essenza.draco.modules.smart_search.application.output.repository.SearchQueryRepository;

/** Edita el registro; exige que exista. */
@Service
public class UpdateSearchQueryService implements UpdateSearchQueryUseCase {

    private final SearchQueryRepository repository;

    public UpdateSearchQueryService(SearchQueryRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public SearchQueryDto update(Long id, UpdateSearchQueryDto input) {
        repository.findById(id).orElseThrow(() -> new NotFoundException("Search query not found: " + id));
        if (input.getLastRunAt() == null) {
            input.setLastRunAt(java.time.Instant.now());
        }
        return repository.update(id, input);
    }
}
