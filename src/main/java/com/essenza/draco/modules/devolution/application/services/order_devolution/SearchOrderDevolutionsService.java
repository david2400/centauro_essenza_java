package com.essenza.draco.modules.devolution.application.services.order_devolution;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.devolution.application.input.order_devolution.SearchOrderDevolutionsUseCase;
import com.essenza.draco.modules.devolution.application.dto.order_devolution.OrderDevolutionDto;
import com.essenza.draco.modules.devolution.application.output.repository.OrderDevolutionRepository;
import com.essenza.draco.shared.common.domain.dto.PageResponse;

/** Búsqueda paginada con texto libre y filtros. */
@Service
@Transactional(readOnly = true)
public class SearchOrderDevolutionsService implements SearchOrderDevolutionsUseCase {

    private final OrderDevolutionRepository repository;

    public SearchOrderDevolutionsService(OrderDevolutionRepository repository) {
        this.repository = repository;
    }

    @Override
    public PageResponse<OrderDevolutionDto> search(String query, String state, Long motiveDevolutionId, Long orderId, Pageable pageable) {
        return PageResponse.from(repository.search(query, state, motiveDevolutionId, orderId, pageable));
    }
}
