package com.essenza.draco.modules.catalog.application.input.attribute;

import java.util.Optional;

import com.essenza.draco.modules.catalog.domain.dto.attribute.ProductTemplateDto;

/** Una plantilla por id. */
public interface FindProductTemplateByIdUseCase {

    Optional<ProductTemplateDto> findById(Long id);
}
