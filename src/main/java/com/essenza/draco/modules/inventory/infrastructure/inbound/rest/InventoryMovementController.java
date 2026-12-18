package com.essenza.draco.modules.inventory.infrastructure.inbound.rest;

import com.essenza.draco.modules.inventory.application.dto.InventoryMovementDto;
import com.essenza.draco.modules.inventory.application.input.movement.FindInventoryMovementsUseCase;
import com.essenza.draco.modules.inventory.application.input.movement.RegisterEntryUseCase;
import com.essenza.draco.modules.inventory.application.input.movement.RegisterExitUseCase;
import com.essenza.draco.modules.inventory.application.input.movement.RegisterTransferUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/inventory/stock/movements")
@RequiredArgsConstructor
public class InventoryMovementController {

    private final RegisterEntryUseCase registerEntry;
    private final RegisterExitUseCase registerExit;
    private final RegisterTransferUseCase registerTransfer;
    private final FindInventoryMovementsUseCase findMovements;

    @PostMapping("/entry")
    @ResponseStatus(HttpStatus.CREATED)
    public InventoryMovementDto entry(@Valid @RequestBody InventoryMovementDto dto) {
        return registerEntry.registerEntry(dto);
    }

    @PostMapping("/exit")
    @ResponseStatus(HttpStatus.CREATED)
    public InventoryMovementDto exit(@Valid @RequestBody InventoryMovementDto dto) {
        return registerExit.registerExit(dto);
    }

    @PostMapping("/transfer")
    @ResponseStatus(HttpStatus.CREATED)
    public InventoryMovementDto transfer(@Valid @RequestBody InventoryMovementDto dto) {
        return registerTransfer.registerTransfer(dto);
    }

    @GetMapping
    public Page<InventoryMovementDto> list(Pageable pageable) {
        return findMovements.list(pageable);
    }
}
