package com.essenza.draco.modules.inventory.application.services.movement;

import com.essenza.draco.modules.inventory.application.dto.InventoryMovementDto;
import com.essenza.draco.modules.inventory.application.dto.SkuRef;
import com.essenza.draco.modules.inventory.application.input.movement.RegisterExitUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RegisterExitService implements RegisterExitUseCase {

    private final InventoryMovementSupport support;

    @Override
    @Transactional
    public InventoryMovementDto registerExit(InventoryMovementDto dto) {
        if (dto.getFromWarehouseId() == null) throw new IllegalArgumentException("fromWarehouseId es obligatorio en una SALIDA");
        SkuRef sku = support.resolve(dto.getProductId(), dto.getSkuId());
        support.issue(sku, dto.getFromWarehouseId(), dto.getQuantity());
        return support.finish(sku, dto.getFromWarehouseId(), null, "EXIT", dto.getQuantity(), dto.getReason(), InventoryMovementSupport.MANUAL);
    }
}
