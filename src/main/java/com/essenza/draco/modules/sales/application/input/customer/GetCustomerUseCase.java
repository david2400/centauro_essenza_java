package com.essenza.draco.modules.sales.application.input.customer;

import com.essenza.draco.modules.sales.application.dto.customer.CustomerDtos.CustomerDetailDto;

/** Ficha 360 del cliente: datos, actividad y posventa según permisos. */
public interface GetCustomerUseCase {

    CustomerDetailDto get(long id);
}
