package com.essenza.draco.modules.sales.application.input.order;

import com.essenza.draco.modules.sales.application.dto.order.OrderActionDto;
import com.essenza.draco.modules.sales.application.dto.order.OrderDto;

/** Marca la orden lista para despacho o retiro. */
public interface ReadyOrderUseCase {

    OrderDto ready(Long orderId, OrderActionDto input);
}
