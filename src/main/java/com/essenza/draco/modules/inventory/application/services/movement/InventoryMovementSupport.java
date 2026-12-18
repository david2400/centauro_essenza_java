package com.essenza.draco.modules.inventory.application.services.movement;

import com.essenza.draco.modules.inventory.application.dto.InventoryMovementDto;
import com.essenza.draco.modules.inventory.application.dto.SkuRef;
import com.essenza.draco.modules.inventory.application.output.repository.InventoryMovementRepository;
import com.essenza.draco.modules.inventory.application.output.repository.LegacyStockProjectionPort;
import com.essenza.draco.modules.inventory.application.output.repository.SkuCatalogPort;
import com.essenza.draco.modules.inventory.application.output.repository.StockItemRepository;
import com.essenza.draco.modules.inventory.domain.model.InsufficientStockException;
import com.essenza.draco.modules.inventory.domain.model.StockItem;
import com.essenza.draco.shared.exceptions.ConflictException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InventoryMovementSupport {

    static final String MANUAL = "MANUAL";

    private final InventoryMovementRepository movementRepository;
    private final StockItemRepository stockItems;
    private final SkuCatalogPort skuCatalog;
    private final LegacyStockProjectionPort legacyProjection;

    SkuRef resolve(Long productId, Long skuId) {
        return skuCatalog.resolve(productId, skuId);
    }

    void receive(SkuRef sku, Long warehouseId, int quantity) {
        StockItem item = stockItems.lockOrEmpty(sku.skuId(), sku.productId(), warehouseId);
        item.receive(quantity);
        stockItems.save(item);
    }

    void issue(SkuRef sku, Long warehouseId, int quantity) {
        StockItem item = stockItems.lockOrEmpty(sku.skuId(), sku.productId(), warehouseId);
        try {
            item.issue(quantity);
        } catch (InsufficientStockException ex) {
            throw new ConflictException("Stock insuficiente en la bodega " + warehouseId + ": disponibles "
                    + ex.getAvailable() + ", solicitadas " + ex.getRequested());
        }
        stockItems.save(item);
    }

    InventoryMovementDto finish(SkuRef sku, Long from, Long to, String type, int quantity, String reason, String source) {
        InventoryMovementDto movement = new InventoryMovementDto();
        movement.setProductId(sku.productId());
        movement.setSkuId(sku.skuId());
        movement.setFromWarehouseId(from);
        movement.setToWarehouseId(to);
        movement.setType(type);
        movement.setQuantity(quantity);
        movement.setReason(reason);
        movement.setReferenceType(source);
        InventoryMovementDto saved = movementRepository.save(movement);
        legacyProjection.refresh(sku.productId());
        return saved;
    }
}
