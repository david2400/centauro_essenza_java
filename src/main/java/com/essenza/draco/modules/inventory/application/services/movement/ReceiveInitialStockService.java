package com.essenza.draco.modules.inventory.application.services.movement;

import com.essenza.draco.modules.inventory.application.dto.SkuRef;
import com.essenza.draco.modules.inventory.application.input.movement.ReceiveInitialStockUseCase;
import com.essenza.draco.modules.inventory.application.output.repository.MainWarehousePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReceiveInitialStockService implements ReceiveInitialStockUseCase {

    private final MainWarehousePort mainWarehouse;
    private final InventoryMovementSupport support;

    @Override
    @Transactional
    public void receiveInitial(Long productId, Long skuId, Long warehouseId, int quantity, String source) {
        if (quantity < 0) throw new IllegalArgumentException("El stock inicial no puede ser negativo");
        if (quantity == 0) {
            return;
        }
        SkuRef sku = support.resolve(productId, skuId);
        Long target = warehouseId == null ? mainWarehouse.mainWarehouseId() : warehouseId;
        support.receive(sku, target, quantity);
        support.finish(sku, null, target, "ENTRY", quantity, "Stock inicial de la variante", source);
    }
}
