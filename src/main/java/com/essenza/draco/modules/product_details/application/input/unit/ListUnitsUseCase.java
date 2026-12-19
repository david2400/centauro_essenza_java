package com.essenza.draco.modules.product_details.application.input.unit;

import java.util.List;

import com.essenza.draco.modules.product_details.application.dto.unit.UnitDto;

/** Unidades ordenadas por magnitud y factor; {@code dimension} filtra; inactivas solo si se piden. */
public interface ListUnitsUseCase {

    List<UnitDto> list(String dimension, boolean includeInactive);
}
