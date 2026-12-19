package com.essenza.draco.modules.sales.application.services.order;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.order.OrderDto;
import com.essenza.draco.modules.sales.application.dto.order.OrderFilter;
import com.essenza.draco.modules.sales.application.input.order.SearchOrdersByFilterUseCase;
import com.essenza.draco.shared.common.domain.dto.PageResponse;

@Service
public class SearchOrdersByFilterService implements SearchOrdersByFilterUseCase {

    private final OrderInsightsSupport support;

    public SearchOrdersByFilterService(OrderInsightsSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<OrderDto> search(OrderFilter filter, Pageable pageable) {
        Page<OrderDto> page = support.insights.search(filter == null ? OrderFilter.NONE : filter, pageable);
        List<OrderDto> rows = support.insights.enrich(page.getContent()).stream().map(OrderSoporte::withNextStates).toList();
        return PageResponse.from(new PageImpl<>(rows, page.getPageable(), page.getTotalElements()));
    }
}
