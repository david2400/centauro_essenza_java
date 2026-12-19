package com.essenza.draco.modules.product_details.application.services.unit;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.product_details.application.dto.unit.UnitDto;
import com.essenza.draco.modules.product_details.application.input.unit.ListUnitsUseCase;
import com.essenza.draco.modules.product_details.domain.model.unit.UnitDimension;
import com.essenza.draco.modules.product_details.domain.model.unit.UnitOfMeasure;

/** Unidades ordenadas por magnitud y factor; inactivas solo si se piden. */
@Service
public class ListUnitsService implements ListUnitsUseCase {

    private final UnitSupport support;

    public ListUnitsService(UnitSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public List<UnitDto> list(String dimension, boolean includeInactive) {
        UnitDimension filter = dimension == null || dimension.isBlank() ? null : UnitDimension.parse(dimension);
        List<UnitOfMeasure> all = support.units.findAll();
        Map<Long, Long> usage = support.units.usageCounts();
        return all.stream()
                .filter(u -> filter == null || u.getDimension() == filter)
                .filter(u -> includeInactive || u.isActive())
                .sorted(UnitSupport.ORDER)
                .map(u -> UnitSupport.toDto(u, all, usage))
                .toList();
    }
}
