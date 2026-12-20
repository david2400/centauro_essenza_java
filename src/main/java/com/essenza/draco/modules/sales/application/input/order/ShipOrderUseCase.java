package com.essenza.draco.modules.sales.application.input.order;

import com.essenza.draco.modules.sales.domain.dto.order.OrderDto;
import com.essenza.draco.modules.sales.domain.dto.order.ShipOrderDto;

/** Despacha la orden con transportadora y guía. */
public interface ShipOrderUseCase {

    OrderDto ship(Long orderId, ShipOrderDto input);
}
