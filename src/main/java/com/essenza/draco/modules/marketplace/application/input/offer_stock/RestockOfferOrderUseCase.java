package com.essenza.draco.modules.marketplace.application.input.offer_stock;


/** Devuelve a la oferta las unidades de una orden devuelta. */
public interface RestockOfferOrderUseCase {

    void restockOrder(Long orderId);
}
