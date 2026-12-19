package com.essenza.draco.modules.catalog.application.input.attribute;

import java.util.List;

import com.essenza.draco.modules.catalog.application.dto.attribute.ProductTemplateDto;

/** Plantillas de producto con sus atributos. */
public interface FindProductTemplatesUseCase {

    List<ProductTemplateDto> findAll();
}
