package com.essenza.draco.modules.product_details.application.services.unit;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.product_details.application.dto.unit.UnitDto;
import com.essenza.draco.modules.product_details.application.input.unit.GetUnitUseCase;
import com.essenza.draco.modules.product_details.domain.model.unit.UnitOfMeasure;

/** Detalle de una unidad con su uso. */
@Service
public class GetUnitService implements GetUnitUseCase {

    private final UnitSupport support;

    public GetUnitService(UnitSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public UnitDto get(Long id) {
        UnitOfMeasure unit = support.require(id);
        return UnitSupport.toDto(unit, support.units.findAll(), support.units.usageCounts());
    }
}
