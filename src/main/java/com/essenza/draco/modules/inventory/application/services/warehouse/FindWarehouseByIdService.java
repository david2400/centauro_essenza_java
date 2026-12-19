package com.essenza.draco.modules.inventory.application.services.warehouse;

import com.essenza.draco.modules.inventory.application.dto.warehouse.WarehouseDto;
import com.essenza.draco.modules.inventory.application.input.warehouse.FindWarehouseByIdUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Una bodega con su resumen de existencias. */
@Service
public class FindWarehouseByIdService implements FindWarehouseByIdUseCase {

    private final WarehouseSoporte soporte;

    public FindWarehouseByIdService(WarehouseSoporte soporte) {
        this.soporte = soporte;
    }

    @Override
    @Transactional(readOnly = true)
    public WarehouseDto findById(Long id) {
        return soporte.toDto(soporte.warehouse(id));
    }
}
