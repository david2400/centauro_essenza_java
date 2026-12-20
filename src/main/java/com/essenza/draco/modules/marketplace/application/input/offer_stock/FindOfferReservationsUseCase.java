package com.essenza.draco.modules.marketplace.application.input.offer_stock;

import java.util.List;

import com.essenza.draco.shared.common.marketplace.OfferStock.Reservation;

/** Reservas de ofertas de una orden. */
public interface FindOfferReservationsUseCase {

    List<Reservation> reservations(Long orderId);
}
