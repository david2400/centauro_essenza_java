package com.essenza.draco.modules.catalog.application.input.attribute;

import com.essenza.draco.modules.catalog.application.dto.attribute.ProductTemplateDto;
import com.essenza.draco.modules.catalog.application.dto.attribute.SaveProductTemplateDto;

/** Edita una plantilla (nombre único). */
public interface UpdateProductTemplateUseCase {

    ProductTemplateDto update(Long id, SaveProductTemplateDto input);
}
