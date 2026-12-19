package com.essenza.draco.modules.sales.application.input.purchase;

import com.essenza.draco.modules.sales.application.dto.purchase.PurchaseDtos.SkuOptionsDto;

/** Quién vende el SKU: tienda propia (precio de catálogo) y ofertas activas en la moneda de venta. */
public interface GetSkuPurchaseOptionsUseCase {

    SkuOptionsDto skuOptions(long skuId);
}
