package com.essenza.draco.modules.inventory.application.services.warehouse;

import com.essenza.draco.modules.inventory.application.dto.warehouse.WarehouseStatsDto;
import com.essenza.draco.modules.inventory.application.input.warehouse.GetWarehouseStatsUseCase;
import com.essenza.draco.modules.inventory.application.output.repository.WarehouseFilter;
import com.essenza.draco.modules.inventory.application.output.repository.WarehouseInsights;
import com.essenza.draco.modules.inventory.application.output.repository.WarehouseRepository;
import com.essenza.draco.modules.inventory.domain.model.warehouse.Warehouse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Totales de bodegas y existencias para el tablero de inventario. */
@Service
public class GetWarehouseStatsService implements GetWarehouseStatsUseCase {

    private final WarehouseRepository warehouses;
    private final WarehouseInsights insights;

    public GetWarehouseStatsService(WarehouseRepository warehouses, WarehouseInsights insights) {
        this.warehouses = warehouses;
        this.insights = insights;
    }

    @Override
    @Transactional(readOnly = true)
    public WarehouseStatsDto stats() {
        Page<Warehouse> all = warehouses.search(new WarehouseFilter(null, null, null, null), PageRequest.of(0, 1000));
        long active = all.getContent().stream().filter(Warehouse::active).count();
        WarehouseInsights.StockSummary totals = insights.totals();
        Warehouse main = warehouses.findMain().orElse(null);
        return new WarehouseStatsDto(all.getTotalElements(), active, all.getTotalElements() - active, totals.onHand(),
                totals.value(), totals.belowMin(), main == null ? null : main.id(), main == null ? null : main.name());
    }
}
