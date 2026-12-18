package com.essenza.draco.modules.marketplace.application.input.payout;

import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.FormatPreviewDto;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.LayoutDto;

/** Muestra del archivo con dos pagos de ejemplo (para configurar el formato sin un lote real). */
public interface PreviewPayoutFormatUseCase {

    FormatPreviewDto previewFormat(LayoutDto layout);
}
