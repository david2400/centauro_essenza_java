package com.essenza.draco.modules.inventory.application.input.warehouse;



/** Elimina una ubicación interna de una bodega. */
public interface DeleteWarehouseLocationUseCase {

    void delete(Long warehouseId, Long id);
}
