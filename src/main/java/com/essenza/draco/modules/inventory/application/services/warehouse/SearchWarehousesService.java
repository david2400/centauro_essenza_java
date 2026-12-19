package com.essenza.draco.modules.inventory.application.services.warehouse;

import com.essenza.draco.modules.inventory.application.dto.warehouse.WarehouseDto;
import com.essenza.draco.modules.inventory.application.input.warehouse.SearchWarehousesUseCase;
import com.essenza.draco.modules.inventory.application.output.repository.WarehouseFilter;
import com.essenza.draco.modules.inventory.application.output.repository.WarehouseRepository;
import com.essenza.draco.modules.inventory.domain.model.warehouse.Warehouse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Bodegas paginadas con su resumen de existencias (una consulta agregada por página). */
@Service
public class SearchWarehousesService implements SearchWarehousesUseCase {

    private final WarehouseRepository warehouses;
    private final WarehouseSoporte soporte;

    public SearchWarehousesService(WarehouseRepository warehouses, WarehouseSoporte soporte) {
        this.warehouses = warehouses;
        this.soporte = soporte;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<WarehouseDto> search(WarehouseFilter filter, Pageable pageable) {
        Page<Warehouse> page = warehouses.search(filter, pageable);
        return new PageImpl<>(soporte.toDtos(page.getContent()), pageable, page.getTotalElements());
    }
}
