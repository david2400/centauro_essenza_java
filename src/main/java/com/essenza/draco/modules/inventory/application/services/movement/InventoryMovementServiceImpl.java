package com.essenza.draco.modules.inventory.application.services.movement;

import com.essenza.draco.modules.inventory.application.dto.InventoryMovementDto;
import com.essenza.draco.modules.inventory.application.dto.StockItemDto;
import com.essenza.draco.modules.inventory.application.input.movement.FindInventoryMovementsUseCase;
import com.essenza.draco.modules.inventory.application.input.movement.ReceiveInitialStockUseCase;
import com.essenza.draco.modules.inventory.application.input.movement.RegisterEntryUseCase;
import com.essenza.draco.modules.inventory.application.input.movement.RegisterExitUseCase;
import com.essenza.draco.modules.inventory.application.input.movement.RegisterTransferUseCase;
import com.essenza.draco.modules.inventory.application.input.stock.AlignStockUseCase;
import com.essenza.draco.modules.inventory.application.input.stock.FindStockUseCase;
import com.essenza.draco.modules.inventory.domain.model.StockItem;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Movimientos de inventario por SKU y bodega (Fase 3).
 *
 * <p>Cada operación bloquea las filas de {@code stock_items} afectadas
 * (SELECT … FOR UPDATE), aplica las reglas del agregado {@link StockItem},
 * registra el movimiento en el ledger y refresca las columnas heredadas.
 */
@Service
@RequiredArgsConstructor
public class InventoryMovementServiceImpl {

    private final RegisterEntryUseCase registerEntry;
    private final RegisterExitUseCase registerExit;
    private final RegisterTransferUseCase registerTransfer;
    private final AlignStockUseCase alignStock;
    private final ReceiveInitialStockUseCase receiveInitialStock;
    private final FindStockUseCase findStock;
    private final FindInventoryMovementsUseCase findMovements;

    @Transactional
    public InventoryMovementDto registerEntry(InventoryMovementDto dto) {
        return registerEntry.registerEntry(dto);
    }

    @Transactional
    public InventoryMovementDto registerExit(InventoryMovementDto dto) {
        return registerExit.registerExit(dto);
    }

    @Transactional
    public InventoryMovementDto registerTransfer(InventoryMovementDto dto) {
        return registerTransfer.registerTransfer(dto);
    }

    @Transactional
    public InventoryMovementDto align(Long productId, Long skuId, int desiredOnHand, String source) {
        return alignStock.align(productId, skuId, desiredOnHand, source);
    }

    @Transactional
    public void receiveInitial(Long productId, Long skuId, Long warehouseId, int quantity, String source) {
        receiveInitialStock.receiveInitial(productId, skuId, warehouseId, quantity, source);
    }

    @Transactional(readOnly = true)
    public List<StockItemDto> find(Long skuId, Long productId, Long warehouseId) {
        return findStock.find(skuId, productId, warehouseId);
    }

    @Transactional(readOnly = true)
    public Page<InventoryMovementDto> list(Pageable pageable) {
        return findMovements.list(pageable);
    }
}
