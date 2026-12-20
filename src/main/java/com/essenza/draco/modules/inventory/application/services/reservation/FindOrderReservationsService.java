package com.essenza.draco.modules.inventory.application.services.reservation;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.inventory.application.output.repository.StockReservationRepository;
import com.essenza.draco.shared.common.inventory.StockReservations.ReservationLine;

/** Reservas de una orden (todas, con su estado). */
@Service("inventoryOrderReservationsService")
@Transactional(readOnly = true)
public class FindOrderReservationsService {

    private final StockReservationRepository reservations;

    public FindOrderReservationsService(StockReservationRepository reservations) {
        this.reservations = reservations;
    }

    public List<ReservationLine> reservations(Long orderId) {
        return reservations.byOrder(orderId).stream()
                .map(reservation -> new ReservationLine(reservation.getId(), reservation.getLineId(), reservation.getSkuId(),
                        reservation.getWarehouseId(), reservation.getQuantity(), reservation.getStatus().name(),
                        reservation.getExpiresAt()))
                .toList();
    }
}
