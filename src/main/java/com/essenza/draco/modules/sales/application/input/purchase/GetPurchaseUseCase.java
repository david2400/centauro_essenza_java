package com.essenza.draco.modules.sales.application.input.purchase;

import com.essenza.draco.modules.sales.application.dto.purchase.PurchaseDtos.PurchaseDetailDto;

/** Detalle de una compra con sus subpedidos y estado derivado. */
public interface GetPurchaseUseCase {

    PurchaseDetailDto get(long purchaseId);
}
