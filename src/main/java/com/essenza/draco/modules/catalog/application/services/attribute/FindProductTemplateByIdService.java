package com.essenza.draco.modules.catalog.application.services.attribute;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.catalog.application.dto.attribute.ProductTemplateDto;
import com.essenza.draco.modules.catalog.application.input.attribute.FindProductTemplateByIdUseCase;

@Service
public class FindProductTemplateByIdService implements FindProductTemplateByIdUseCase {

    private final ProductTemplateCrudSupport support;

    public FindProductTemplateByIdService(ProductTemplateCrudSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProductTemplateDto> findById(Long id) {
        return support.templates.findById(id).map(template -> support.templateDtos.toDtos(List.of(template)).get(0));
    }
}
