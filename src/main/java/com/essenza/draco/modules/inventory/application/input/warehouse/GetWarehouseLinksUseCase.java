package com.essenza.draco.modules.inventory.application.input.warehouse;

import com.essenza.draco.modules.inventory.application.dto.warehouse.WarehouseLinksDto;

/** Tiendas y cajas vinculadas a una bodega. */
public interface GetWarehouseLinksUseCase {

    WarehouseLinksDto links(Long warehouseId);
}
