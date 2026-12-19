package com.essenza.draco.modules.catalog.application.services.attribute;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.catalog.application.dto.attribute.AttributeDto;
import com.essenza.draco.modules.catalog.application.input.attribute.FindAttributesUseCase;

@Service
public class FindAttributesService implements FindAttributesUseCase {

    private final AttributeCrudSupport support;

    public FindAttributesService(AttributeCrudSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttributeDto> findAll() {
        return support.attributeDtos.toDtos(support.attributes.findAll());
    }
}
