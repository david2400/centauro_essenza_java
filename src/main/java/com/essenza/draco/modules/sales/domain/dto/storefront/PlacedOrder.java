package com.essenza.draco.modules.sales.domain.dto.storefront;

import com.essenza.draco.modules.sales.domain.dto.purchase.PurchaseDtos.PurchaseDetailDto;
import com.essenza.draco.modules.sales.domain.dto.storefront.StorefrontDtos.CheckoutResultDto;

/** Compra abierta en la tienda: lo que recibe el comprador y la compra creada. */
public record PlacedOrder(CheckoutResultDto result, PurchaseDetailDto purchase) {
}
