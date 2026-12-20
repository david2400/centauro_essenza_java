package com.essenza.draco.modules.inventory.application.input.warehouse;

import com.essenza.draco.modules.inventory.domain.dto.warehouse.SaveWarehouseDto;
import com.essenza.draco.modules.inventory.domain.dto.warehouse.WarehouseDto;

public interface UpdateWarehouseUseCase {
    WarehouseDto update(Long id, SaveWarehouseDto input);
}
