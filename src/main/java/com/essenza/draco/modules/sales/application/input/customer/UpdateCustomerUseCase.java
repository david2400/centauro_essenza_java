package com.essenza.draco.modules.sales.application.input.customer;

import com.essenza.draco.modules.sales.application.dto.customer.CustomerDtos.CustomerDetailDto;
import com.essenza.draco.modules.sales.application.dto.customer.CustomerDtos.SaveCustomerRequest;

/** Edita un cliente con control de versión (409 si otro lo cambió). */
public interface UpdateCustomerUseCase {

    CustomerDetailDto update(long id, SaveCustomerRequest request);
}
