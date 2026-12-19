package com.essenza.draco.modules.catalog.application.input.attribute;

import java.util.List;

import com.essenza.draco.modules.catalog.application.dto.attribute.AttributeDto;

/** Atributos del catálogo con sus opciones. */
public interface FindAttributesUseCase {

    List<AttributeDto> findAll();
}
