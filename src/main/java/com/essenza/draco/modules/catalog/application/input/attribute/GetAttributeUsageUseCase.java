package com.essenza.draco.modules.catalog.application.input.attribute;

import com.essenza.draco.modules.catalog.application.dto.attribute.AttributeUsageDto;

/** Dónde se usa un atributo (plantillas, productos, variantes). */
public interface GetAttributeUsageUseCase {

    AttributeUsageDto usage(Long id);
}
