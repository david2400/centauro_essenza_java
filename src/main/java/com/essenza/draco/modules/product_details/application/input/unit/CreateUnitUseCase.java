package com.essenza.draco.modules.product_details.application.input.unit;

import com.essenza.draco.modules.product_details.application.dto.unit.SaveUnitDto;
import com.essenza.draco.modules.product_details.application.dto.unit.UnitDto;

/** Crea una unidad; la primera de una magnitud pasa a ser la base y elegir otra reescala los factores. */
public interface CreateUnitUseCase {

    UnitDto create(SaveUnitDto input);
}
