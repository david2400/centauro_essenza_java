package com.essenza.draco.modules.smart_search.application.services.search_query;


import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.smart_search.application.input.search_query.DeleteSearchQueryUseCase;
import com.essenza.draco.modules.smart_search.application.output.repository.SearchQueryRepository;

/** Elimina el registro. */
@Service
public class DeleteSearchQueryService implements DeleteSearchQueryUseCase {

    private final SearchQueryRepository repository;

    public DeleteSearchQueryService(SearchQueryRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public boolean deleteById(Long id) {
        return repository.deleteById(id);
    }
}
