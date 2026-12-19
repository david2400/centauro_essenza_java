package com.essenza.draco.modules.catalog.application.input.variant;

import com.essenza.draco.modules.catalog.application.dto.variant.CreateAxisOptionDto;
import com.essenza.draco.modules.catalog.application.dto.variant.VariantMatrixDto;

/** Crea un valor nuevo en un atributo de tipo opción desde la matriz de variantes. */
public interface CreateVariantAxisOptionUseCase {

    VariantMatrixDto.Option createOption(Long productId, CreateAxisOptionDto input);
}
