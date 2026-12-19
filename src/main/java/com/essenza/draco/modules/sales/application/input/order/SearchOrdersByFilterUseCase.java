package com.essenza.draco.modules.sales.application.input.order;

import org.springframework.data.domain.Pageable;

import com.essenza.draco.modules.sales.application.dto.order.OrderDto;
import com.essenza.draco.modules.sales.application.dto.order.OrderFilter;
import com.essenza.draco.shared.common.domain.dto.PageResponse;

/** Listado con filtros y datos calculados (siguientes estados posibles). */
public interface SearchOrdersByFilterUseCase {

    PageResponse<OrderDto> search(OrderFilter filter, Pageable pageable);
}
