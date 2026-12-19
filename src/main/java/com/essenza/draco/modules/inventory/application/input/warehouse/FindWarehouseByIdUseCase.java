package com.essenza.draco.modules.inventory.application.input.warehouse;

import com.essenza.draco.modules.inventory.application.dto.warehouse.WarehouseDto;

/** Una bodega con su resumen de existencias. */
public interface FindWarehouseByIdUseCase {

    WarehouseDto findById(Long id);
}
