package com.essenza.draco.modules.catalog.application.services.attribute;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.catalog.application.dto.attribute.ProductTemplateDto;
import com.essenza.draco.modules.catalog.application.dto.attribute.SaveProductTemplateDto;
import com.essenza.draco.modules.catalog.application.input.attribute.UpdateProductTemplateUseCase;
import com.essenza.draco.modules.catalog.domain.model.attribute.ProductTemplate;
import com.essenza.draco.shared.exceptions.NotFoundException;

@Service
public class UpdateProductTemplateService implements UpdateProductTemplateUseCase {

    private final ProductTemplateCrudSupport support;

    public UpdateProductTemplateService(ProductTemplateCrudSupport support) {
        this.support = support;
    }

    @Override
    @Transactional
    public ProductTemplateDto update(Long id, SaveProductTemplateDto input) {
        support.templates.findById(id).orElseThrow(() -> new NotFoundException("Plantilla no encontrada: " + id));
        ProductTemplate template = ProductTemplateCrudSupport.toDomain(id, input);
        support.validate(template, id);
        return support.templateDtos.toDtos(List.of(support.templates.save(template))).get(0);
    }
}
