package com.essenza.draco.modules.catalog.application.services.attribute;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.catalog.application.dto.attribute.AttributeDto;
import com.essenza.draco.modules.catalog.application.dto.attribute.SaveAttributeDto;
import com.essenza.draco.modules.catalog.application.input.attribute.CreateAttributeUseCase;
import com.essenza.draco.modules.catalog.domain.model.attribute.Attribute;

@Service
public class CreateAttributeService implements CreateAttributeUseCase {

    private final AttributeCrudSupport support;

    public CreateAttributeService(AttributeCrudSupport support) {
        this.support = support;
    }

    @Override
    @Transactional
    public AttributeDto create(SaveAttributeDto input) {
        Attribute attribute = AttributeCrudSupport.toDomain(null, input);
        support.checkCodeAndUnit(attribute, null);
        return support.attributeDtos.toDtos(List.of(support.attributes.save(attribute))).get(0);
    }
}
