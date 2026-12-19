package com.essenza.draco.modules.catalog.application.services.attribute;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.catalog.application.dto.attribute.AttributeDto;
import com.essenza.draco.modules.catalog.application.dto.attribute.SaveAttributeDto;
import com.essenza.draco.modules.catalog.application.input.attribute.UpdateAttributeUseCase;
import com.essenza.draco.modules.catalog.domain.model.attribute.Attribute;
import com.essenza.draco.modules.catalog.domain.model.attribute.AttributeOption;
import com.essenza.draco.modules.catalog.domain.model.attribute.AttributeRuleViolation;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.exceptions.NotFoundException;

@Service
public class UpdateAttributeService implements UpdateAttributeUseCase {

    private final AttributeCrudSupport support;

    public UpdateAttributeService(AttributeCrudSupport support) {
        this.support = support;
    }

    @Override
    @Transactional
    public AttributeDto update(Long id, SaveAttributeDto input) {
        Attribute current = support.attributes.findById(id)
                .orElseThrow(() -> new NotFoundException("Atributo no encontrado: " + id));
        Attribute attribute = AttributeCrudSupport.toDomain(id, input);
        support.checkCodeAndUnit(attribute, id);

        boolean used = !support.attributes.inUse(Set.of(id)).isEmpty();
        BigDecimal rescale = support.unitChange(current, attribute);
        if (used && current.getDataType() != attribute.getDataType()) {
            throw new ConflictException("No se puede cambiar el tipo de \"" + current.getName()
                    + "\": ya se usa en plantillas o productos.");
        }
        Set<Long> currentOptionIds = current.getOptions().stream().map(AttributeOption::id).collect(Collectors.toSet());
        Set<Long> keptOptionIds = new HashSet<>();
        for (AttributeOption option : attribute.getOptions()) {
            if (option.id() == null) {
                continue;
            }
            if (!currentOptionIds.contains(option.id())) {
                throw new AttributeRuleViolation("La opción " + option.id() + " no pertenece al atributo.");
            }
            keptOptionIds.add(option.id());
        }
        Set<Long> removed = new HashSet<>(currentOptionIds);
        removed.removeAll(keptOptionIds);
        Set<Long> removedInUse = support.attributes.optionsInUse(removed);
        if (!removedInUse.isEmpty()) {
            String values = current.getOptions().stream()
                    .filter(option -> removedInUse.contains(option.id()))
                    .map(AttributeOption::value)
                    .collect(Collectors.joining("\", \""));
            throw new ConflictException("No se puede quitar \"" + values + "\": hay productos o variantes que la usan.");
        }
        Attribute saved = support.attributes.save(attribute);
        if (rescale != null) {
            support.attributes.rescaleNumberValues(id, rescale);
        }
        return support.attributeDtos.toDtos(List.of(saved)).get(0);
    }
}
