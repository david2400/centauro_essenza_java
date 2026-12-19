package com.essenza.draco.modules.sales.application.input.customer;

import com.essenza.draco.modules.sales.application.dto.customer.CustomerDtos.CustomerDetailDto;
import com.essenza.draco.modules.sales.application.dto.customer.CustomerDtos.SaveCustomerRequest;

/** Registra un cliente desde el panel. */
public interface CreateCustomerUseCase {

    CustomerDetailDto create(SaveCustomerRequest request);
}
