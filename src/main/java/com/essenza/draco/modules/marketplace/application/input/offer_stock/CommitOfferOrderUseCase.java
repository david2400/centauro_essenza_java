package com.essenza.draco.modules.marketplace.application.input.offer_stock;


/** Confirma las reservas de ofertas de una orden pagada. */
public interface CommitOfferOrderUseCase {

    void commitOrder(Long orderId);
}
