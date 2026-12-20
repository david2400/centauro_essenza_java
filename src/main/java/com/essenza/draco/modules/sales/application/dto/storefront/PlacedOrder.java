package com.essenza.draco.modules.sales.application.dto.storefront;

import com.essenza.draco.modules.sales.application.dto.purchase.PurchaseDtos.PurchaseDetailDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CheckoutResultDto;

/** Compra abierta en la tienda: lo que recibe el comprador y la compra creada. */
public record PlacedOrder(CheckoutResultDto result, PurchaseDetailDto purchase) {
}
