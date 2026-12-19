package com.essenza.draco.modules.inventory.application.services.warehouse;

import com.essenza.draco.modules.inventory.application.dto.SkuRef;
import com.essenza.draco.modules.inventory.application.dto.warehouse.UpdateMinThresholdDto;
import com.essenza.draco.modules.inventory.application.dto.warehouse.WarehouseStockDto;
import com.essenza.draco.modules.inventory.application.input.warehouse.UpdateWarehouseMinUseCase;
import com.essenza.draco.modules.inventory.application.output.repository.SkuCatalogPort;
import com.essenza.draco.modules.inventory.application.output.repository.StockItemRepository;
import com.essenza.draco.modules.inventory.application.output.repository.WarehouseInsights;
import com.essenza.draco.modules.inventory.domain.model.StockItem;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Cambia el umbral mínimo de un SKU en una bodega. */
@Service
public class UpdateWarehouseMinService implements UpdateWarehouseMinUseCase {

    private final WarehouseInsights insights;
    private final StockItemRepository stockItems;
    private final SkuCatalogPort skus;
    private final WarehouseSoporte soporte;

    public UpdateWarehouseMinService(WarehouseInsights insights, StockItemRepository stockItems, SkuCatalogPort skus,
                                     WarehouseSoporte soporte) {
        this.insights = insights;
        this.stockItems = stockItems;
        this.skus = skus;
        this.soporte = soporte;
    }

    @Override
    @Transactional
    public WarehouseStockDto updateMin(Long warehouseId, Long skuId, UpdateMinThresholdDto input) {
        soporte.warehouse(warehouseId);
        SkuRef sku = skus.resolve(null, skuId);
        StockItem item = stockItems.lockOrEmpty(sku.skuId(), sku.productId(), warehouseId);
        item.changeMinThreshold(input.minThreshold());
        stockItems.save(item);
        return insights.line(warehouseId, sku.skuId()).map(WarehouseSoporte::stockDto).orElseThrow();
    }
}
