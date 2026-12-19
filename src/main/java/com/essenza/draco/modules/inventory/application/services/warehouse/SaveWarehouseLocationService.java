package com.essenza.draco.modules.inventory.application.services.warehouse;

import com.essenza.draco.modules.inventory.application.dto.warehouse.SaveLocationDto;
import com.essenza.draco.modules.inventory.application.dto.warehouse.WarehouseLocationDto;
import com.essenza.draco.modules.inventory.application.input.warehouse.SaveWarehouseLocationUseCase;
import com.essenza.draco.modules.inventory.application.output.repository.WarehouseLocationRepository;
import com.essenza.draco.modules.inventory.domain.model.warehouse.LocationType;
import com.essenza.draco.modules.inventory.domain.model.warehouse.WarehouseLocation;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.exceptions.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Crea o actualiza una ubicación interna (id null = alta), con código único por bodega. */
@Service
public class SaveWarehouseLocationService implements SaveWarehouseLocationUseCase {

    private final WarehouseLocationRepository locations;
    private final WarehouseSoporte soporte;

    public SaveWarehouseLocationService(WarehouseLocationRepository locations, WarehouseSoporte soporte) {
        this.locations = locations;
        this.soporte = soporte;
    }

    @Override
    @Transactional
    public WarehouseLocationDto save(Long warehouseId, Long id, SaveLocationDto in) {
        soporte.warehouse(warehouseId);
        if (id != null) {
            locations.findById(id).filter(l -> l.warehouseId().equals(warehouseId))
                    .orElseThrow(() -> new NotFoundException("La bodega no tiene la ubicación " + id + "."));
        }
        WarehouseLocation location = new WarehouseLocation(id, warehouseId, in.code(), in.zone(), in.aisle(), in.rack(),
                in.level(), LocationType.of(in.locationType()), in.capacityUnits(), in.active() == null || in.active());
        if (locations.existsCode(warehouseId, location.code(), id)) {
            throw new ConflictException("Ya existe la ubicación " + location.code() + " en esta bodega.");
        }
        return WarehouseLocationSupport.toDto(locations.save(location));
    }
}
