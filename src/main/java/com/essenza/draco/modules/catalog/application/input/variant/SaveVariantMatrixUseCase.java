package com.essenza.draco.modules.catalog.application.input.variant;

import com.essenza.draco.modules.catalog.application.dto.variant.SaveVariantMatrixDto;
import com.essenza.draco.modules.catalog.application.dto.variant.SaveVariantMatrixResultDto;

/** Guarda la matriz de variantes en una sola transacción: ejes, valores, combinaciones y stock inicial. */
public interface SaveVariantMatrixUseCase {

    SaveVariantMatrixResultDto save(Long productId, SaveVariantMatrixDto input);
}
