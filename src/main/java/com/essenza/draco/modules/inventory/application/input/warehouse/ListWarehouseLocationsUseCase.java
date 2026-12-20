package com.essenza.draco.modules.inventory.application.input.warehouse;

import com.essenza.draco.modules.inventory.domain.dto.warehouse.WarehouseLocationDto;

import java.util.List;

/** Ubicaciones internas de una bodega. */
public interface ListWarehouseLocationsUseCase {

    List<WarehouseLocationDto> list(Long warehouseId);
}
