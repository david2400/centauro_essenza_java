package com.essenza.draco.modules.inventory.application.input.warehouse;

import com.essenza.draco.modules.inventory.application.dto.warehouse.SaveLocationDto;
import com.essenza.draco.modules.inventory.application.dto.warehouse.WarehouseLocationDto;

/** Crea o actualiza una ubicación interna (id null = alta), con código único por bodega. */
public interface SaveWarehouseLocationUseCase {

    WarehouseLocationDto save(Long warehouseId, Long id, SaveLocationDto input);
}
