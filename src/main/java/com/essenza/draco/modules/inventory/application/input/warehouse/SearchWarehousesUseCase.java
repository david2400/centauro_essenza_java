package com.essenza.draco.modules.inventory.application.input.warehouse;

import com.essenza.draco.modules.inventory.application.dto.warehouse.WarehouseDto;
import com.essenza.draco.modules.inventory.application.output.repository.WarehouseFilter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/** Bodegas paginadas con su resumen de existencias (una consulta agregada por página). */
public interface SearchWarehousesUseCase {

    Page<WarehouseDto> search(WarehouseFilter filter, Pageable pageable);
}
