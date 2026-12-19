package com.essenza.draco.modules.product_details.application.services.unit;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.product_details.application.dto.unit.UnitConversionDto;
import com.essenza.draco.modules.product_details.application.input.unit.ConvertUnitUseCase;
import com.essenza.draco.modules.product_details.domain.model.unit.UnitOfMeasure;
import com.essenza.draco.modules.product_details.domain.model.unit.UnitRuleViolation;

/** Convierte un valor entre unidades de la misma magnitud. */
@Service
public class ConvertUnitService implements ConvertUnitUseCase {

    private final UnitSupport support;

    public ConvertUnitService(UnitSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public UnitConversionDto convert(BigDecimal value, String from, String to) {
        if (value == null) {
            throw new UnitRuleViolation("Indica el valor a convertir.");
        }
        UnitOfMeasure source = support.resolve(from);
        UnitOfMeasure target = support.resolve(to);
        BigDecimal result = source.convert(value, target);
        return new UnitConversionDto(value, source.getCode(), source.getSymbol(), target.getCode(), target.getSymbol(), result);
    }
}
