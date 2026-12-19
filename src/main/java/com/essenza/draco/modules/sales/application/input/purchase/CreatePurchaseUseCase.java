package com.essenza.draco.modules.sales.application.input.purchase;

import com.essenza.draco.modules.sales.application.dto.purchase.PurchaseDtos.CreatePurchaseRequest;
import com.essenza.draco.modules.sales.application.dto.purchase.PurchaseDtos.PurchaseDetailDto;

/** Compra multivendedor: un subpedido (orden) por vendedor, cada uno con sus pagos, reservas y flujo. */
public interface CreatePurchaseUseCase {

    PurchaseDetailDto create(CreatePurchaseRequest input);
}
