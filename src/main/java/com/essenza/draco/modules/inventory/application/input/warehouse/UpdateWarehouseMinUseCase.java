package com.essenza.draco.modules.inventory.application.input.warehouse;

import com.essenza.draco.modules.inventory.application.dto.warehouse.UpdateMinThresholdDto;
import com.essenza.draco.modules.inventory.application.dto.warehouse.WarehouseStockDto;

/** Cambia el umbral mínimo de un SKU en una bodega. */
public interface UpdateWarehouseMinUseCase {

    WarehouseStockDto updateMin(Long warehouseId, Long skuId, UpdateMinThresholdDto input);
}
