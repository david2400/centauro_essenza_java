package com.essenza.draco.modules.marketplace.application.input.offer_stock;


/** Reserva unidades de una oferta para una línea de orden, con decremento atómico. */
public interface ReserveOfferLineUseCase {

    void reserveLine(long companyId, Long offerId, Long orderId, Long lineId, int quantity);
}
