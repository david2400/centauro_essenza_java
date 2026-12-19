package com.essenza.draco.modules.product_details.application.input.unit;

import java.math.BigDecimal;

import com.essenza.draco.modules.product_details.application.dto.unit.UnitConversionDto;

/** Convierte un valor entre unidades de la misma magnitud; {@code from}/{@code to}: código o id. */
public interface ConvertUnitUseCase {

    UnitConversionDto convert(BigDecimal value, String from, String to);
}
