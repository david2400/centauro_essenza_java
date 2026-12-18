package com.essenza.draco.modules.inventory.application.input.movement;

import com.essenza.draco.modules.inventory.application.dto.InventoryMovementDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface FindInventoryMovementsUseCase {

    Page<InventoryMovementDto> list(Pageable pageable);
}
