package com.essenza.draco.modules.sales.application.input.order;

import java.util.List;

import com.essenza.draco.modules.sales.application.dto.order.CustomerLookupDto;

/** Clientes de órdenes anteriores para autocompletar. */
public interface LookupOrderCustomersUseCase {

    List<CustomerLookupDto> customers(String query);
}
