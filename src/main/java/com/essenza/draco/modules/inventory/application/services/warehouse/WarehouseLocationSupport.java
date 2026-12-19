package com.essenza.draco.modules.inventory.application.services.warehouse;

import com.essenza.draco.modules.inventory.application.dto.warehouse.WarehouseLocationDto;
import com.essenza.draco.modules.inventory.domain.model.warehouse.WarehouseLocation;

/** Armado del DTO de las ubicaciones internas de una bodega. */
final class WarehouseLocationSupport {

    private WarehouseLocationSupport() {
    }

    static WarehouseLocationDto toDto(WarehouseLocation l) {
        return new WarehouseLocationDto(l.id(), l.warehouseId(), l.code(), l.zone(), l.aisle(), l.rack(), l.level(),
                l.type().name(), l.capacityUnits(), l.active());
    }
}
