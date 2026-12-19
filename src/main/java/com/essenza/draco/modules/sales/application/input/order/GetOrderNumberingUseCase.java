package com.essenza.draco.modules.sales.application.input.order;

import com.essenza.draco.modules.sales.application.dto.order.OrderNumberingDto;

/** Numeración actual de las órdenes. */
public interface GetOrderNumberingUseCase {

    OrderNumberingDto numbering();
}
