package com.essenza.draco.modules.inventory.application.services.movement;

import com.essenza.draco.modules.inventory.application.dto.InventoryMovementDto;
import com.essenza.draco.modules.inventory.application.dto.SkuRef;
import com.essenza.draco.modules.inventory.application.input.movement.RegisterTransferUseCase;
import com.essenza.draco.modules.inventory.application.output.repository.StockItemRepository;
import com.essenza.draco.modules.inventory.domain.model.StockItem;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RegisterTransferService implements RegisterTransferUseCase {

    private final StockItemRepository stockItems;
    private final InventoryMovementSupport support;

    @Override
    @Transactional
    public InventoryMovementDto registerTransfer(InventoryMovementDto dto) {
        Long from = dto.getFromWarehouseId();
        Long to = dto.getToWarehouseId();
        if (from == null || to == null) throw new IllegalArgumentException("fromWarehouseId y toWarehouseId son obligatorios en un TRASLADO");
        if (Objects.equals(from, to)) throw new IllegalArgumentException("La bodega de origen y la de destino deben ser distintas");
        SkuRef sku = support.resolve(dto.getProductId(), dto.getSkuId());
        // Orden fijo de bloqueo (menor id primero) para evitar interbloqueos entre traslados cruzados.
        if (from < to) {
            support.issue(sku, from, dto.getQuantity());
            support.receive(sku, to, dto.getQuantity());
        } else {
            StockItem target = stockItems.lockOrEmpty(sku.skuId(), sku.productId(), to);
            support.issue(sku, from, dto.getQuantity());
            target.receive(dto.getQuantity());
            stockItems.save(target);
        }
        return support.finish(sku, from, to, "TRANSFER", dto.getQuantity(), dto.getReason(), InventoryMovementSupport.MANUAL);
    }
}
