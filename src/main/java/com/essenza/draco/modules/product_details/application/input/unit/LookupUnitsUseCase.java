package com.essenza.draco.modules.product_details.application.input.unit;

import java.util.List;

import com.essenza.draco.modules.product_details.application.dto.unit.UnitDto;
import com.essenza.draco.shared.common.lookup.LookupRequest;

/** Búsqueda ligera (activas) por código, símbolo o nombre; {@code dimensions} filtra. */
public interface LookupUnitsUseCase {

    List<UnitDto> lookup(LookupRequest request, List<String> dimensions);
}
