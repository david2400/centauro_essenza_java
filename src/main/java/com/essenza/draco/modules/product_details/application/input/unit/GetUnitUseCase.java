package com.essenza.draco.modules.product_details.application.input.unit;

import com.essenza.draco.modules.product_details.domain.dto.unit.UnitDto;

/** Detalle de una unidad con su uso. */
public interface GetUnitUseCase {

    UnitDto get(Long id);
}
