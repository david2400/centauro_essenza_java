package com.essenza.draco.modules.marketplace.application.input.consignment;

import com.essenza.draco.modules.marketplace.application.dto.ConsignmentDtos.AdjustmentRequest;
import com.essenza.draco.modules.marketplace.application.dto.ConsignmentDtos.DocumentDto;

/** Conteo físico: deja el saldo del SKU en la bodega en lo contado (documento ADJUSTMENT). */
public interface AdjustConsignmentStockUseCase {

    DocumentDto adjust(AdjustmentRequest request);
}
