package com.essenza.draco.modules.inventory.application.input.supplier;

import com.essenza.draco.modules.inventory.domain.dto.supplier.SaveSupplierDto;
import com.essenza.draco.modules.inventory.domain.dto.supplier.SupplierDto;

public interface UpdateSupplierUseCase {
    SupplierDto update(Long id, SaveSupplierDto input);
}
