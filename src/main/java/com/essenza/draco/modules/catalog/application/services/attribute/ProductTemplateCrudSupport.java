package com.essenza.draco.modules.catalog.application.services.attribute;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.essenza.draco.modules.catalog.application.dto.attribute.SaveProductTemplateDto;
import com.essenza.draco.modules.catalog.application.dto.attribute.TemplateAttributeDto;
import com.essenza.draco.modules.catalog.application.output.repository.AttributeRepository;
import com.essenza.draco.modules.catalog.application.output.repository.ProductTemplateRepository;
import com.essenza.draco.modules.catalog.domain.model.attribute.Attribute;
import com.essenza.draco.modules.catalog.domain.model.attribute.ProductTemplate;
import com.essenza.draco.modules.catalog.domain.model.attribute.TemplateAttribute;
import com.essenza.draco.shared.exceptions.ConflictException;

/**
 * Lógica compartida de las plantillas de producto: nombre único y validación de los atributos
 * contra sus definiciones.
 */
@Service
public class ProductTemplateCrudSupport {

    final ProductTemplateRepository templates;
    final AttributeRepository attributes;
    final ProductTemplateDtosService templateDtos;

    public ProductTemplateCrudSupport(ProductTemplateRepository templates, AttributeRepository attributes,
                                      ProductTemplateDtosService templateDtos) {
        this.templates = templates;
        this.attributes = attributes;
        this.templateDtos = templateDtos;
    }

    void validate(ProductTemplate template, Long excludeId) {
        if (templates.existsActiveName(template.getName(), excludeId)) {
            throw new ConflictException("Ya existe una plantilla llamada \"" + template.getName() + "\".");
        }
        Set<Long> ids = template.getAttributes().stream().map(TemplateAttribute::attributeId).collect(Collectors.toSet());
        Map<Long, Attribute> definitions = attributes.findByIds(ids).stream()
                .collect(Collectors.toMap(Attribute::getId, Function.identity()));
        template.validateAgainst(definitions);
    }

    static ProductTemplate toDomain(Long id, SaveProductTemplateDto input) {
        List<TemplateAttribute> items = new ArrayList<>();
        List<TemplateAttributeDto> source = input.attributes() == null ? List.of() : input.attributes();
        for (int index = 0; index < source.size(); index++) {
            TemplateAttributeDto item = source.get(index);
            items.add(new TemplateAttribute(item.attributeId(), Boolean.TRUE.equals(item.required()),
                    Boolean.TRUE.equals(item.variantAxis()), Boolean.TRUE.equals(item.filterable()),
                    item.position() != null ? item.position() : index));
        }
        return new ProductTemplate(id, input.name(), input.description(), items);
    }
}
