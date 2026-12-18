package com.essenza.draco.modules.inventory.application.services.movement;

import com.essenza.draco.modules.inventory.application.dto.InventoryMovementDto;
import com.essenza.draco.modules.inventory.application.dto.SkuRef;
import com.essenza.draco.modules.inventory.application.input.stock.AlignStockUseCase;
import com.essenza.draco.modules.inventory.application.output.repository.MainWarehousePort;
import com.essenza.draco.modules.inventory.application.output.repository.StockItemRepository;
import com.essenza.draco.modules.inventory.domain.model.InsufficientStockException;
import com.essenza.draco.modules.inventory.domain.model.StockItem;
import com.essenza.draco.shared.exceptions.ConflictException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AlignStockService implements AlignStockUseCase {

    private final StockItemRepository stockItems;
    private final MainWarehousePort mainWarehouse;
    private final InventoryMovementSupport support;

    @Override
    @Transactional
    public InventoryMovementDto align(Long productId, Long skuId, int desiredOnHand, String source) {
        if (desiredOnHand < 0) throw new IllegalArgumentException("El stock no puede ser negativo");
        SkuRef sku = support.resolve(productId, skuId);
        int delta = desiredOnHand - stockItems.totalOnHand(sku.skuId());
        if (delta == 0) {
            return null;
        }
        Long main = mainWarehouse.mainWarehouseId();
        String reason = "Ajuste desde la ficha del producto (stock total " + desiredOnHand + ")";
        if (delta > 0) {
            support.receive(sku, main, delta);
            return support.finish(sku, null, main, "ENTRY", delta, reason, source);
        }
        StockItem item = stockItems.lockOrEmpty(sku.skuId(), sku.productId(), main);
        try {
            item.issue(-delta);
        } catch (InsufficientStockException ex) {
            throw new ConflictException("No se puede bajar el stock a " + desiredOnHand + " desde la ficha: la bodega principal solo tiene "
                    + ex.getAvailable() + " unidades disponibles. Registra salidas o traslados en las demás bodegas.");
        }
        stockItems.save(item);
        return support.finish(sku, main, null, "EXIT", -delta, reason, source);
    }
}
