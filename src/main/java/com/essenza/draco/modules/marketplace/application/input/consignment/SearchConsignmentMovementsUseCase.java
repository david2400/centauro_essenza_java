package com.essenza.draco.modules.marketplace.application.input.consignment;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.essenza.draco.modules.marketplace.application.dto.ConsignmentDtos.MovementDto;
import com.essenza.draco.modules.marketplace.application.dto.ConsignmentDtos.MovementFilter;

/** Movimientos de consignación con paginado en servidor. */
public interface SearchConsignmentMovementsUseCase {

    Page<MovementDto> movements(MovementFilter filter, Pageable pageable);
}
