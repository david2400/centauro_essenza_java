package com.essenza.draco.modules.marketplace.application.input.seller_invoice;

import com.essenza.draco.modules.marketplace.application.dto.SellerInvoiceDtos.PeriodPreviewDto;

/** Vista previa del periodo: qué se facturaría a cada vendedor y qué falta. */
public interface PreviewSellerInvoicesUseCase {

    PeriodPreviewDto preview(String periodText);
}
