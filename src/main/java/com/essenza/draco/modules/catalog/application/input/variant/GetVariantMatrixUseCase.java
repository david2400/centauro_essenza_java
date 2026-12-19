package com.essenza.draco.modules.catalog.application.input.variant;

import com.essenza.draco.modules.catalog.application.dto.variant.VariantMatrixDto;

/** Matriz de variantes de un producto: ejes, valores y combinaciones con su estado. */
public interface GetVariantMatrixUseCase {

    VariantMatrixDto get(Long productId);
}
