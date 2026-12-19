package com.essenza.draco.modules.smart_search.application.services.search_query;

import java.util.Optional;

import com.essenza.draco.modules.smart_search.application.dto.search_query.SearchQueryDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.smart_search.application.input.search_query.FindSearchQueryByIdUseCase;
import com.essenza.draco.modules.smart_search.application.output.repository.SearchQueryRepository;

/** Detalle del registro. */
@Service
public class FindSearchQueryByIdService implements FindSearchQueryByIdUseCase {

    private final SearchQueryRepository repository;

    public FindSearchQueryByIdService(SearchQueryRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<SearchQueryDto> findById(Long id) {
        return repository.findById(id);
    }
}
