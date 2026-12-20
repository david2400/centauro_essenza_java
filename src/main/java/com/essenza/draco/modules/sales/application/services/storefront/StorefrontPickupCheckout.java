package com.essenza.draco.modules.sales.application.services.storefront;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.order.SaveOrderDetailsDto;
import com.essenza.draco.modules.sales.application.dto.purchase.PurchaseDtos.CreatePurchaseRequest;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.BuyerInput;
import com.essenza.draco.modules.sales.application.dto.storefront.PlacedOrder;
import com.essenza.draco.modules.sales.application.input.storefront.PlaceStoreOrderUseCase;
import com.essenza.draco.shared.common.sales.StorefrontCheckout;

/** Compras de la tienda armadas por otros módulos: un SKU propio con retiro en una sede (p. ej. la cita de un servicio). */
@Service
public class StorefrontPickupCheckout implements StorefrontCheckout {

    private final StorefrontSupport support;
    private final PlaceStoreOrderUseCase placeOrder;

    public StorefrontPickupCheckout(StorefrontSupport support, PlaceStoreOrderUseCase placeOrder) {
        this.support = support;
        this.placeOrder = placeOrder;
    }

    @Override
    public long storeCompany() {
        return support.company();
    }

    @Override
    public long purchaseFor(String token, String clientKey) {
        return support.purchaseOf(token, support.company(), clientKey);
    }

    @Override
    @Transactional
    public Placed pickupOrder(PickupOrder order, String clientKey) {
        Buyer b = order.buyer();
        BuyerInput buyer = b == null ? null : new BuyerInput(b.name(), b.docType(), b.docNumber(), b.email(), b.phone());
        PlacedOrder placed = placeOrder.place(buyer, order.acceptTerms(), order.paymentMethodId(), clientKey,
                valid -> new CreatePurchaseRequest(StorefrontSupport.onlineOrder(StorefrontSupport.customer(valid, null, null),
                        new SaveOrderDetailsDto.Delivery("PICKUP", order.storeId(), valid.name(), valid.phone(), null, null, null, null, null,
                                null, null, null, null, order.deliveryNote(), null, null, order.promisedDate()), null, order.customerNotes()),
                        List.of(new CreatePurchaseRequest.Line(order.skuId(), null, 1))));
        var purchase = placed.purchase();
        return new Placed(placed.result().token(), placed.result().purchaseNumber(), placed.result().total(), placed.result().checkoutUrl(),
                purchase.id(), purchase.subOrders().get(0).orderId(), purchase.customerName());
    }
}
