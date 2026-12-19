package com.essenza.draco.modules.catalog.application.services.attribute;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.catalog.application.dto.attribute.ProductTemplateDto;
import com.essenza.draco.modules.catalog.application.dto.attribute.SaveProductTemplateDto;
import com.essenza.draco.modules.catalog.application.input.attribute.CreateProductTemplateUseCase;
import com.essenza.draco.modules.catalog.domain.model.attribute.ProductTemplate;

@Service
public class CreateProductTemplateService implements CreateProductTemplateUseCase {

    private final ProductTemplateCrudSupport support;

    public CreateProductTemplateService(ProductTemplateCrudSupport support) {
        this.support = support;
    }

    @Override
    @Transactional
    public ProductTemplateDto create(SaveProductTemplateDto input) {
        ProductTemplate template = ProductTemplateCrudSupport.toDomain(null, input);
        support.validate(template, null);
        return support.templateDtos.toDtos(List.of(support.templates.save(template))).get(0);
    }
}
