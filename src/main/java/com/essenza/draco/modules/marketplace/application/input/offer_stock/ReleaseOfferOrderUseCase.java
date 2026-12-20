package com.essenza.draco.modules.marketplace.application.input.offer_stock;


/** Libera las reservas de ofertas de una orden cancelada o vencida. */
public interface ReleaseOfferOrderUseCase {

    void releaseOrder(Long orderId, boolean expired);
}
