package com.essenza.draco.modules.product_details.application.services.unit;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.product_details.domain.dto.unit.SaveUnitDto;
import com.essenza.draco.modules.product_details.domain.dto.unit.UnitDto;
import com.essenza.draco.modules.product_details.application.input.unit.CreateUnitUseCase;
import com.essenza.draco.modules.product_details.application.input.unit.GetUnitUseCase;
import com.essenza.draco.modules.product_details.domain.model.unit.UnitDimension;
import com.essenza.draco.modules.product_details.domain.model.unit.UnitOfMeasure;

/** Crea una unidad; la primera de una magnitud pasa a ser la base y elegir otra reescala los factores. */
@Service
@Transactional
public class CreateUnitService implements CreateUnitUseCase {

    private final UnitSupport support;
    private final GetUnitUseCase getUnit;

    public CreateUnitService(UnitSupport support, GetUnitUseCase getUnit) {
        this.support = support;
        this.getUnit = getUnit;
    }

    @Override
    public UnitDto create(SaveUnitDto input) {
        UnitDimension dimension = UnitDimension.parse(input.dimension());
        String code = UnitOfMeasure.normalizeCode(input.code() == null || input.code().isBlank()
                ? UnitSupport.deriveCode(input.symbol() != null && !input.symbol().isBlank() ? input.symbol() : input.name())
                : input.code());
        support.checkUnique(code, input.name(), null);
        List<UnitOfMeasure> siblings = support.siblings(dimension, null);
        boolean first = dimension != UnitDimension.OTHER && siblings.stream().noneMatch(UnitOfMeasure::isBase);
        boolean wantsBase = dimension != UnitDimension.OTHER && (first || Boolean.TRUE.equals(input.base()));
        BigDecimal factor = dimension == UnitDimension.OTHER || first ? BigDecimal.ONE : UnitSupport.requireFactor(input.factor());

        UnitOfMeasure draft = new UnitOfMeasure(null, code, input.symbol(), input.name(), dimension, factor,
                false, UnitSupport.decimalsOf(input, dimension), input.active() == null || input.active() || wantsBase);
        UnitOfMeasure saved = support.units.save(first ? draft.rescaled(BigDecimal.ONE, true) : draft);
        if (wantsBase && !first) {
            support.promoteToBase(saved);
            saved = support.require(saved.getId());
        }
        return getUnit.get(saved.getId());
    }
}
