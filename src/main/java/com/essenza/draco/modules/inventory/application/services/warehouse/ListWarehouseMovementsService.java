package com.essenza.draco.modules.inventory.application.services.warehouse;

import com.essenza.draco.modules.inventory.application.dto.warehouse.WarehouseMovementDto;
import com.essenza.draco.modules.inventory.application.input.warehouse.ListWarehouseMovementsUseCase;
import com.essenza.draco.modules.inventory.application.output.repository.WarehouseInsights;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Movimientos recientes de una bodega. */
@Service
public class ListWarehouseMovementsService implements ListWarehouseMovementsUseCase {

    private final WarehouseInsights insights;
    private final WarehouseSoporte soporte;

    public ListWarehouseMovementsService(WarehouseInsights insights, WarehouseSoporte soporte) {
        this.insights = insights;
        this.soporte = soporte;
    }

    @Override
    @Transactional(readOnly = true)
    public List<WarehouseMovementDto> movements(Long warehouseId, int limit) {
        soporte.warehouse(warehouseId);
        return insights.movements(warehouseId, Math.max(1, Math.min(limit, 100))).stream().map(m -> {
            boolean in = warehouseId.equals(m.toWarehouseId());
            return new WarehouseMovementDto(m.id(), m.type(), in ? "IN" : "OUT", m.skuId(), m.skuCode(), m.productName(),
                    m.quantity(), in ? m.fromName() : m.toName(), m.reason(), m.referenceType(), m.referenceId(),
                    m.createdAt());
        }).toList();
    }
}
