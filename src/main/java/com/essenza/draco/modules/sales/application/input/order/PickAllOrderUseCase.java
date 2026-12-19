package com.essenza.draco.modules.sales.application.input.order;

import com.essenza.draco.modules.sales.application.dto.order.OrderActionDto;
import com.essenza.draco.modules.sales.application.dto.order.OrderDto;

/** Prepara todas las líneas de una vez. */
public interface PickAllOrderUseCase {

    OrderDto pickAll(Long orderId, OrderActionDto input);
}
