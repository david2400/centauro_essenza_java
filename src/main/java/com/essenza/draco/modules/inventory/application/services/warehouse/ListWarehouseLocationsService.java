package com.essenza.draco.modules.inventory.application.services.warehouse;

import com.essenza.draco.modules.inventory.application.dto.warehouse.WarehouseLocationDto;
import com.essenza.draco.modules.inventory.application.input.warehouse.ListWarehouseLocationsUseCase;
import com.essenza.draco.modules.inventory.application.output.repository.WarehouseLocationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Ubicaciones internas de una bodega. */
@Service
public class ListWarehouseLocationsService implements ListWarehouseLocationsUseCase {

    private final WarehouseLocationRepository locations;
    private final WarehouseSoporte soporte;

    public ListWarehouseLocationsService(WarehouseLocationRepository locations, WarehouseSoporte soporte) {
        this.locations = locations;
        this.soporte = soporte;
    }

    @Override
    @Transactional(readOnly = true)
    public List<WarehouseLocationDto> list(Long warehouseId) {
        soporte.warehouse(warehouseId);
        return locations.list(warehouseId).stream().map(WarehouseLocationSupport::toDto).toList();
    }
}
