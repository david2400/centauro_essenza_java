package com.essenza.draco.modules.sales.application.input.storefront;

import java.util.function.Function;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.BuyerInput;
import com.essenza.draco.modules.sales.application.dto.purchase.PurchaseDtos.CreatePurchaseRequest;
import com.essenza.draco.modules.sales.domain.model.storefront.StorefrontRules.Buyer;
import com.essenza.draco.modules.sales.application.services.storefront.StorefrontService.PlacedOrder;

/** Compra armada por otro flujo de la tienda (p. ej. reservar un servicio) con las mismas validaciones del carrito. */
public interface PlaceStoreOrderUseCase {

    PlacedOrder place(BuyerInput buyerInput, Boolean acceptTerms, Long paymentMethodId, String clientKey,
                      Function<Buyer, CreatePurchaseRequest> order);
}
