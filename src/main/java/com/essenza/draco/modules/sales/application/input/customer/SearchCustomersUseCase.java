package com.essenza.draco.modules.sales.application.input.customer;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.essenza.draco.modules.sales.application.dto.customer.CustomerDtos.CustomerSummaryDto;

/** Clientes de la empresa con totales de compra (paginado). */
public interface SearchCustomersUseCase {

    Page<CustomerSummaryDto> search(String q, Pageable pageable);
}
