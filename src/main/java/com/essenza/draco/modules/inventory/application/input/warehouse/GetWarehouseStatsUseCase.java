package com.essenza.draco.modules.inventory.application.input.warehouse;

import com.essenza.draco.modules.inventory.application.dto.warehouse.WarehouseStatsDto;

/** Totales de bodegas y existencias para el tablero de inventario. */
public interface GetWarehouseStatsUseCase {

    WarehouseStatsDto stats();
}
