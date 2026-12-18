package com.essenza.draco.modules.inventory.application.services.movement;

import com.essenza.draco.modules.inventory.application.dto.InventoryMovementDto;
import com.essenza.draco.modules.inventory.application.dto.SkuRef;
import com.essenza.draco.modules.inventory.application.input.movement.RegisterEntryUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RegisterEntryService implements RegisterEntryUseCase {

    private final InventoryMovementSupport support;

    @Override
    @Transactional
    public InventoryMovementDto registerEntry(InventoryMovementDto dto) {
        if (dto.getToWarehouseId() == null) throw new IllegalArgumentException("toWarehouseId es obligatorio en una ENTRADA");
        SkuRef sku = support.resolve(dto.getProductId(), dto.getSkuId());
        support.receive(sku, dto.getToWarehouseId(), dto.getQuantity());
        return support.finish(sku, null, dto.getToWarehouseId(), "ENTRY", dto.getQuantity(), dto.getReason(), InventoryMovementSupport.MANUAL);
    }
}
