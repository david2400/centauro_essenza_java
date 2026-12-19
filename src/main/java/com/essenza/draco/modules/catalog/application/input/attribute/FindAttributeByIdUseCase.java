package com.essenza.draco.modules.catalog.application.input.attribute;

import java.util.Optional;

import com.essenza.draco.modules.catalog.application.dto.attribute.AttributeDto;

/** Un atributo por id. */
public interface FindAttributeByIdUseCase {

    Optional<AttributeDto> findById(Long id);
}
