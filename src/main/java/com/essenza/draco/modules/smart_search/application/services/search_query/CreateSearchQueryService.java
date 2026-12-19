package com.essenza.draco.modules.smart_search.application.services.search_query;

import com.essenza.draco.modules.smart_search.application.dto.search_query.CreateSearchQueryDto;
import com.essenza.draco.modules.smart_search.application.dto.search_query.SearchQueryDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.smart_search.application.input.search_query.CreateSearchQueryUseCase;
import com.essenza.draco.modules.smart_search.application.output.repository.SearchQueryRepository;

/** Crea el registro con sus valores por defecto. */
@Service
public class CreateSearchQueryService implements CreateSearchQueryUseCase {

    private final SearchQueryRepository repository;

    public CreateSearchQueryService(SearchQueryRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public SearchQueryDto create(CreateSearchQueryDto input) {
        if (input.getLastRunAt() == null) {
            input.setLastRunAt(java.time.Instant.now());
        }
        return repository.create(input);
    }
}
