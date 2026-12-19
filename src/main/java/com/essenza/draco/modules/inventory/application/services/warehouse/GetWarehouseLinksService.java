package com.essenza.draco.modules.inventory.application.services.warehouse;

import com.essenza.draco.modules.inventory.application.dto.warehouse.WarehouseLinksDto;
import com.essenza.draco.modules.inventory.application.input.warehouse.GetWarehouseLinksUseCase;
import com.essenza.draco.modules.inventory.application.output.repository.WarehouseInsights;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Tiendas y cajas vinculadas a una bodega. */
@Service
public class GetWarehouseLinksService implements GetWarehouseLinksUseCase {

    private final WarehouseInsights insights;
    private final WarehouseSoporte soporte;

    public GetWarehouseLinksService(WarehouseInsights insights, WarehouseSoporte soporte) {
        this.insights = insights;
        this.soporte = soporte;
    }

    @Override
    @Transactional(readOnly = true)
    public WarehouseLinksDto links(Long warehouseId) {
        soporte.warehouse(warehouseId);
        return new WarehouseLinksDto(
                insights.stores(warehouseId).stream()
                        .map(s -> new WarehouseLinksDto.LinkedStore(s.id(), s.code(), s.name(), s.active())).toList(),
                insights.registers(warehouseId).stream()
                        .map(r -> new WarehouseLinksDto.LinkedRegister(r.id(), r.name(), r.storeName(), r.active(), r.own()))
                        .toList());
    }
}
