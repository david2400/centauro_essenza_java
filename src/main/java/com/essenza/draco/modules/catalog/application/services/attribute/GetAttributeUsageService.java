package com.essenza.draco.modules.catalog.application.services.attribute;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.catalog.application.dto.attribute.AttributeUsageDto;
import com.essenza.draco.modules.catalog.application.input.attribute.GetAttributeUsageUseCase;
import com.essenza.draco.shared.exceptions.NotFoundException;

@Service
public class GetAttributeUsageService implements GetAttributeUsageUseCase {

    private final AttributeCrudSupport support;

    public GetAttributeUsageService(AttributeCrudSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public AttributeUsageDto usage(Long id) {
        support.attributes.findById(id).orElseThrow(() -> new NotFoundException("Atributo no encontrado: " + id));
        return support.attributes.usage(id);
    }
}
