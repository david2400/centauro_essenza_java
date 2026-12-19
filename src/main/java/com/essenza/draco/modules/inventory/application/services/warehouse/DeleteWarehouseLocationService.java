package com.essenza.draco.modules.inventory.application.services.warehouse;

import com.essenza.draco.modules.inventory.application.input.warehouse.DeleteWarehouseLocationUseCase;
import com.essenza.draco.modules.inventory.application.output.repository.WarehouseLocationRepository;
import com.essenza.draco.shared.exceptions.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Elimina una ubicación interna de una bodega. */
@Service
public class DeleteWarehouseLocationService implements DeleteWarehouseLocationUseCase {

    private final WarehouseLocationRepository locations;

    public DeleteWarehouseLocationService(WarehouseLocationRepository locations) {
        this.locations = locations;
    }

    @Override
    @Transactional
    public void delete(Long warehouseId, Long id) {
        locations.findById(id).filter(l -> l.warehouseId().equals(warehouseId))
                .orElseThrow(() -> new NotFoundException("La bodega no tiene la ubicación " + id + "."));
        locations.delete(id);
    }
}
