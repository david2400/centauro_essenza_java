package com.essenza.draco.modules.sales.application.services.order;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.order.OrderDto;
import com.essenza.draco.modules.sales.application.dto.order.OrderFilter;
import com.essenza.draco.modules.sales.application.input.order.SearchOrdersByFilterUseCase;
import com.essenza.draco.modules.sales.application.input.order.SearchOrdersUseCase;
import com.essenza.draco.shared.common.domain.dto.PageResponse;

/** Búsqueda paginada de órdenes por texto y estado. */
@Service
public class SearchOrdersService implements SearchOrdersUseCase {

    private final SearchOrdersByFilterUseCase searchByFilter;

    public SearchOrdersService(SearchOrdersByFilterUseCase searchByFilter) {
        this.searchByFilter = searchByFilter;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<OrderDto> search(String query, String state, Pageable pageable) {
        return searchByFilter.search(new OrderFilter(query, state, null, null, null, null, null, null, null), pageable);
    }
}
