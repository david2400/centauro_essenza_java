package com.essenza.draco.modules.smart_search.application.services.search_query;

import java.util.List;

import com.essenza.draco.modules.smart_search.application.dto.search_query.SearchQueryDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.smart_search.application.input.search_query.FindSearchQueriesUseCase;
import com.essenza.draco.modules.smart_search.application.output.repository.SearchQueryRepository;

/** Todos los registros. */
@Service
public class FindSearchQueriesService implements FindSearchQueriesUseCase {

    private final SearchQueryRepository repository;

    public FindSearchQueriesService(SearchQueryRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SearchQueryDto> findAll() {
        return repository.findAll();
    }
}
