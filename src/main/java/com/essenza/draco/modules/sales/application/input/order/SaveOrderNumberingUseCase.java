package com.essenza.draco.modules.sales.application.input.order;

import com.essenza.draco.modules.sales.application.dto.order.OrderNumberingDto;

/** Edita prefijo, relleno y próximo número de las órdenes. */
public interface SaveOrderNumberingUseCase {

    OrderNumberingDto saveNumbering(OrderNumberingDto input);
}
