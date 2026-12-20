package com.essenza.draco.modules.product_details.application.services.unit;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.product_details.domain.dto.unit.SaveUnitDto;
import com.essenza.draco.modules.product_details.domain.dto.unit.UnitDto;
import com.essenza.draco.modules.product_details.domain.dto.unit.UnitUsage;
import com.essenza.draco.modules.product_details.application.input.unit.GetUnitUseCase;
import com.essenza.draco.modules.product_details.application.input.unit.UpdateUnitUseCase;
import com.essenza.draco.modules.product_details.domain.model.unit.UnitDimension;
import com.essenza.draco.modules.product_details.domain.model.unit.UnitOfMeasure;
import com.essenza.draco.modules.product_details.domain.model.unit.UnitRuleViolation;
import com.essenza.draco.shared.exceptions.ConflictException;

/** Edita una unidad: no se cambia la magnitud si está en uso ni se quita la base sin elegir otra. */
@Service
@Transactional
public class UpdateUnitService implements UpdateUnitUseCase {

    private final UnitSupport support;
    private final GetUnitUseCase getUnit;

    public UpdateUnitService(UnitSupport support, GetUnitUseCase getUnit) {
        this.support = support;
        this.getUnit = getUnit;
    }

    @Override
    public UnitDto update(Long id, SaveUnitDto input) {
        UnitOfMeasure current = support.require(id);
        UnitDimension dimension = input.dimension() == null || input.dimension().isBlank()
                ? current.getDimension() : UnitDimension.parse(input.dimension());
        String code = input.code() == null || input.code().isBlank() ? current.getCode() : UnitOfMeasure.normalizeCode(input.code());
        support.checkUnique(code, input.name(), id);

        boolean dimensionChanged = dimension != current.getDimension();
        if (dimensionChanged) {
            UnitUsage usage = support.units.usage(id);
            if (usage.total() > 0) {
                throw new ConflictException("No se puede cambiar la magnitud: la unidad se usa en " + usage.describe() + ".");
            }
            if (current.isBase() && !support.siblings(current.getDimension(), id).isEmpty()) {
                throw new ConflictException("Es la unidad base de " + current.getDimension()
                        + ": elige otra base antes de moverla de magnitud.");
            }
        }
        if (!dimensionChanged && current.isBase() && Boolean.FALSE.equals(input.base())) {
            throw new UnitRuleViolation("Para quitar la base, marca otra unidad de la magnitud como base.");
        }

        List<UnitOfMeasure> siblings = support.siblings(dimension, id);
        boolean onlyOne = dimension != UnitDimension.OTHER && siblings.stream().noneMatch(UnitOfMeasure::isBase);
        boolean keepBase = !dimensionChanged && current.isBase();
        boolean wantsBase = dimension != UnitDimension.OTHER && (onlyOne || keepBase || Boolean.TRUE.equals(input.base()));
        BigDecimal factor;
        if (dimension == UnitDimension.OTHER || onlyOne || keepBase) {
            factor = BigDecimal.ONE;
        } else {
            factor = input.factor() != null ? input.factor() : dimensionChanged ? UnitSupport.requireFactor(null) : current.getFactor();
        }
        boolean active = input.active() == null ? current.isActive() : input.active();
        if ((keepBase || onlyOne) && !active) {
            throw new UnitRuleViolation("La unidad base de una magnitud no se puede desactivar.");
        }

        UnitOfMeasure updated = new UnitOfMeasure(id, code, input.symbol() == null ? current.getSymbol() : input.symbol(),
                input.name(), dimension, factor, keepBase || onlyOne, UnitSupport.decimalsOf(input, dimension, current.getDecimals()), active);
        support.units.save(updated);
        if (wantsBase && !(keepBase || onlyOne)) {
            support.promoteToBase(support.require(id));
        }
        return getUnit.get(id);
    }
}
