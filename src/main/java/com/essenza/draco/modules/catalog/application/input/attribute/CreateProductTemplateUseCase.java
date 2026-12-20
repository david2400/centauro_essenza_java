package com.essenza.draco.modules.catalog.application.input.attribute;

import com.essenza.draco.modules.catalog.domain.dto.attribute.ProductTemplateDto;
import com.essenza.draco.modules.catalog.domain.dto.attribute.SaveProductTemplateDto;

/** Crea una plantilla validando sus atributos contra las definiciones. */
public interface CreateProductTemplateUseCase {

    ProductTemplateDto create(SaveProductTemplateDto input);
}
