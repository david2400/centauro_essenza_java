package com.essenza.draco.modules.sales.application.input.order;

import com.essenza.draco.modules.sales.application.dto.order.OrderFilter;
import com.essenza.draco.modules.sales.application.dto.order.OrderSummaryDto;

/** KPIs del listado de órdenes con los mismos filtros. */
public interface GetOrderSummaryUseCase {

    OrderSummaryDto summary(OrderFilter filter);
}
