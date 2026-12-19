package com.essenza.draco.modules.catalog.application.services.attribute;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.essenza.draco.modules.catalog.application.dto.attribute.AttributeOptionDto;
import com.essenza.draco.modules.catalog.application.dto.attribute.SaveAttributeDto;
import com.essenza.draco.modules.catalog.application.output.repository.AttributeRepository;
import com.essenza.draco.modules.catalog.domain.model.attribute.Attribute;
import com.essenza.draco.modules.catalog.domain.model.attribute.AttributeDataType;
import com.essenza.draco.modules.catalog.domain.model.attribute.AttributeOption;
import com.essenza.draco.modules.catalog.domain.model.attribute.AttributeRuleViolation;
import com.essenza.draco.shared.exceptions.ConflictException;

/**
 * Lógica compartida de los atributos del catálogo: código y unidad válidos, conversión de valores
 * numéricos al cambiar la unidad dentro de la misma magnitud y armado del dominio.
 */
@Service
public class AttributeCrudSupport {

    final AttributeRepository attributes;
    final AttributeDtosService attributeDtos;

    public AttributeCrudSupport(AttributeRepository attributes, AttributeDtosService attributeDtos) {
        this.attributes = attributes;
        this.attributeDtos = attributeDtos;
    }

    void checkCodeAndUnit(Attribute attribute, Long excludeId) {
        if (attributes.existsActiveCode(attribute.getCode(), excludeId)) {
            throw new ConflictException("Ya existe un atributo con el código \"" + attribute.getCode() + "\".");
        }
        if (attribute.getUnitId() != null && !attributes.unitExists(attribute.getUnitId())) {
            throw new AttributeRuleViolation("La unidad " + attribute.getUnitId() + " no existe.");
        }
    }

    /**
     * Cambio de unidad de un atributo numérico con valores guardados: dentro de la misma
     * magnitud devuelve el multiplicador para convertirlos (ml → L: 0.001); a otra magnitud,
     * o quitando/poniendo unidad, es un conflicto porque los números cambiarían de sentido.
     * {@code null} si no hay nada que convertir.
     */
    BigDecimal unitChange(Attribute current, Attribute next) {
        if (current.getDataType() != AttributeDataType.NUMBER || next.getDataType() != AttributeDataType.NUMBER
                || Objects.equals(current.getUnitId(), next.getUnitId())) {
            return null;
        }
        long values = attributes.countNumberValues(current.getId());
        if (values == 0) {
            return null;
        }
        Optional<AttributeRepository.UnitInfo> from = current.getUnitId() == null ? Optional.empty() : attributes.unit(current.getUnitId());
        Optional<AttributeRepository.UnitInfo> to = next.getUnitId() == null ? Optional.empty() : attributes.unit(next.getUnitId());
        if (from.isEmpty() || to.isEmpty() || !from.get().dimension().equals(to.get().dimension())
                || "OTHER".equals(from.get().dimension())) {
            throw new ConflictException("No se puede cambiar la unidad de \"" + current.getName() + "\" a otra magnitud: "
                    + values + " producto(s) tienen un valor guardado. Elige una unidad de la misma magnitud.");
        }
        return from.get().factor().divide(to.get().factor(), new MathContext(20, RoundingMode.HALF_UP));
    }

    static Attribute toDomain(Long id, SaveAttributeDto input) {
        AttributeDataType type = AttributeDataType.parse(input.dataType());
        List<AttributeOption> options = new ArrayList<>();
        List<AttributeOptionDto> source = input.options() == null ? List.of() : input.options();
        for (int index = 0; index < source.size(); index++) {
            AttributeOptionDto option = source.get(index);
            int position = option.position() != null ? option.position() : index;
            options.add(new AttributeOption(option.id(), option.value(), position));
        }
        Long unitId = type == AttributeDataType.NUMBER ? input.unitId() : null;
        return new Attribute(id, input.code(), input.name(), input.description(), type, unitId,
                type == AttributeDataType.OPTION ? options : List.of());
    }
}
