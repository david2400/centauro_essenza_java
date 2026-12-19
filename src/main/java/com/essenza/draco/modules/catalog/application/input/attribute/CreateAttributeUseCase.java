package com.essenza.draco.modules.catalog.application.input.attribute;

import com.essenza.draco.modules.catalog.application.dto.attribute.AttributeDto;
import com.essenza.draco.modules.catalog.application.dto.attribute.SaveAttributeDto;

/** Crea un atributo (código único, unidad existente). */
public interface CreateAttributeUseCase {

    AttributeDto create(SaveAttributeDto input);
}
