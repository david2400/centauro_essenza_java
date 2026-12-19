package com.essenza.draco.modules.catalog.application.services.attribute;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.catalog.application.dto.attribute.ProductTemplateDto;
import com.essenza.draco.modules.catalog.application.input.attribute.FindProductTemplatesUseCase;

@Service
public class FindProductTemplatesService implements FindProductTemplatesUseCase {

    private final ProductTemplateCrudSupport support;

    public FindProductTemplatesService(ProductTemplateCrudSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductTemplateDto> findAll() {
        return support.templateDtos.toDtos(support.templates.findAll());
    }
}
