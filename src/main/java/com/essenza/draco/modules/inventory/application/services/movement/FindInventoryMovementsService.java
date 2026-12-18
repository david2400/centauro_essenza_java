package com.essenza.draco.modules.inventory.application.services.movement;

import com.essenza.draco.modules.inventory.application.dto.InventoryMovementDto;
import com.essenza.draco.modules.inventory.application.input.movement.FindInventoryMovementsUseCase;
import com.essenza.draco.modules.inventory.application.output.repository.InventoryMovementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FindInventoryMovementsService implements FindInventoryMovementsUseCase {

    private final InventoryMovementRepository movementRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<InventoryMovementDto> list(Pageable pageable) {
        return movementRepository.findAll(pageable);
    }
}
