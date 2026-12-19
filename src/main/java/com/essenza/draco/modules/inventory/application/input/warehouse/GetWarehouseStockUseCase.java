package com.essenza.draco.modules.inventory.application.input.warehouse;

import com.essenza.draco.modules.inventory.application.dto.warehouse.WarehouseStockDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/** Existencias valorizadas de una bodega, opcionalmente solo las que están bajo el mínimo. */
public interface GetWarehouseStockUseCase {

    Page<WarehouseStockDto> stock(Long warehouseId, String q, boolean belowMinOnly, Pageable pageable);
}
