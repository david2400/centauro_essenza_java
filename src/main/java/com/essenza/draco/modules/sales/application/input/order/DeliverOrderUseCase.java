package com.essenza.draco.modules.sales.application.input.order;

import com.essenza.draco.modules.sales.domain.dto.order.OrderActionDto;
import com.essenza.draco.modules.sales.domain.dto.order.OrderDto;

/** Marca la orden como entregada. */
public interface DeliverOrderUseCase {

    OrderDto deliver(Long orderId, OrderActionDto input);
}
