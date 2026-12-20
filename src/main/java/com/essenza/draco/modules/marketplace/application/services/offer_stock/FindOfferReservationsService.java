package com.essenza.draco.modules.marketplace.application.services.offer_stock;

import com.essenza.draco.modules.marketplace.application.input.offer_stock.FindOfferReservationsUseCase;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.output.repository.OfferSaleStore;
import com.essenza.draco.shared.common.marketplace.OfferStock.Reservation;

/** Reservas vigentes de un pedido. */
@Service
@Transactional
public class FindOfferReservationsService implements FindOfferReservationsUseCase {

    private final OfferSaleStore store;

    public FindOfferReservationsService(OfferSaleStore store) {
        this.store = store;
    }

    @Transactional(readOnly = true)
    public List<Reservation> reservations(Long orderId) {
        return store.reservations(orderId, false).stream()
                .map(r -> new Reservation(r.id(), r.offerId(), r.lineId(), r.quantity(), r.status().name()))
                .toList();
    }
}
