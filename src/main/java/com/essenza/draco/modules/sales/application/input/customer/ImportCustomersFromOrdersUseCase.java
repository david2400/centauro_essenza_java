package com.essenza.draco.modules.sales.application.input.customer;

import com.essenza.draco.modules.sales.application.dto.customer.CustomerDtos.ImportResultDto;

/** Registra como clientes los documentos de órdenes anteriores (idempotente). */
public interface ImportCustomersFromOrdersUseCase {

    ImportResultDto importFromOrders();
}
