package com.essenza.draco.modules.catalog.application.input.attribute;

import com.essenza.draco.modules.catalog.application.dto.attribute.ProductTemplateDto;
import com.essenza.draco.modules.catalog.application.dto.attribute.SaveProductTemplateDto;

/** Crea una plantilla validando sus atributos contra las definiciones. */
public interface CreateProductTemplateUseCase {

    ProductTemplateDto create(SaveProductTemplateDto input);
}
