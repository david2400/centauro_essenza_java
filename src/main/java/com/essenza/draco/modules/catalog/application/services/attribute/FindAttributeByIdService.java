package com.essenza.draco.modules.catalog.application.services.attribute;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.catalog.application.dto.attribute.AttributeDto;
import com.essenza.draco.modules.catalog.application.input.attribute.FindAttributeByIdUseCase;

@Service
public class FindAttributeByIdService implements FindAttributeByIdUseCase {

    private final AttributeCrudSupport support;

    public FindAttributeByIdService(AttributeCrudSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AttributeDto> findById(Long id) {
        return support.attributes.findById(id).map(attribute -> support.attributeDtos.toDtos(List.of(attribute)).get(0));
    }
}
