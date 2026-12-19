package com.essenza.draco.modules.catalog.application.input.attribute;

import com.essenza.draco.modules.catalog.application.dto.attribute.AttributeDto;
import com.essenza.draco.modules.catalog.application.dto.attribute.SaveAttributeDto;

/** Edita un atributo: tipo bloqueado si está en uso, opciones en uso no se quitan, unidad con rescala de valores. */
public interface UpdateAttributeUseCase {

    AttributeDto update(Long id, SaveAttributeDto input);
}
