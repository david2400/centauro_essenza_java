package com.essenza.draco.modules.product_details.application.input.unit;

import com.essenza.draco.modules.product_details.application.dto.unit.SaveUnitDto;
import com.essenza.draco.modules.product_details.application.dto.unit.UnitDto;

/** Edita una unidad sin cambiar su magnitud si está en uso. */
public interface UpdateUnitUseCase {

    UnitDto update(Long id, SaveUnitDto input);
}
