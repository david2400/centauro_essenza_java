package com.essenza.draco.modules.sales.application.input.order;

import com.essenza.draco.modules.sales.application.dto.order.OrderDto;
import com.essenza.draco.modules.sales.application.dto.order.PickOrderDto;

/** Prepara unidades por línea; la primera unidad pasa la orden de PAID a PROCESSING. */
public interface PickOrderUseCase {

    OrderDto pick(Long orderId, PickOrderDto input);
}
