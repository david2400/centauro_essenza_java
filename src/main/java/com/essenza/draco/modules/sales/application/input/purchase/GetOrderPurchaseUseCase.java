package com.essenza.draco.modules.sales.application.input.purchase;

import com.essenza.draco.modules.sales.application.dto.purchase.PurchaseDtos.OrderPurchaseDto;

/** Compra y vendedor de una orden; 404 si la orden no es un subpedido de una compra de la empresa. */
public interface GetOrderPurchaseUseCase {

    OrderPurchaseDto ofOrder(long orderId);
}
