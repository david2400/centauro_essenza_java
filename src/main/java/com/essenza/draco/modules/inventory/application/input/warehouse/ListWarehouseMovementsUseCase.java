package com.essenza.draco.modules.inventory.application.input.warehouse;

import com.essenza.draco.modules.inventory.application.dto.warehouse.WarehouseMovementDto;

import java.util.List;

/** Movimientos recientes de una bodega. */
public interface ListWarehouseMovementsUseCase {

    List<WarehouseMovementDto> movements(Long warehouseId, int limit);
}
