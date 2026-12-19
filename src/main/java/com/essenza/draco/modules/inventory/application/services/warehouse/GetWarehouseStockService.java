package com.essenza.draco.modules.inventory.application.services.warehouse;

import com.essenza.draco.modules.inventory.application.dto.warehouse.WarehouseStockDto;
import com.essenza.draco.modules.inventory.application.input.warehouse.GetWarehouseStockUseCase;
import com.essenza.draco.modules.inventory.application.output.repository.WarehouseInsights;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Existencias valorizadas de una bodega, opcionalmente solo las que están bajo el mínimo. */
@Service
public class GetWarehouseStockService implements GetWarehouseStockUseCase {

    private final WarehouseInsights insights;
    private final WarehouseSoporte soporte;

    public GetWarehouseStockService(WarehouseInsights insights, WarehouseSoporte soporte) {
        this.insights = insights;
        this.soporte = soporte;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<WarehouseStockDto> stock(Long warehouseId, String q, boolean belowMinOnly, Pageable pageable) {
        soporte.warehouse(warehouseId);
        return insights.stock(warehouseId, q, belowMinOnly, pageable).map(WarehouseSoporte::stockDto);
    }
}
