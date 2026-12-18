package com.essenza.draco.modules.inventory.application.services.reservation;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.inventory.application.output.repository.StockItemRepository;
import com.essenza.draco.modules.inventory.application.output.repository.StockReservationRepository;
import com.essenza.draco.modules.inventory.domain.model.StockItem;
import com.essenza.draco.modules.inventory.domain.model.StockReservation;

/** Libera lo reservado por una orden; {@code expired} marca la reserva como vencida. */
@Service
@Transactional(propagation = Propagation.REQUIRED)
public class ReleaseOrderReservationsService {

    private final StockReservationRepository reservations;
    private final StockItemRepository stockItems;

    public ReleaseOrderReservationsService(StockReservationRepository reservations, StockItemRepository stockItems) {
        this.reservations = reservations;
        this.stockItems = stockItems;
    }

    public void releaseOrder(Long orderId, boolean expired) {
        for (StockReservation reservation : StockReservationSupport.sorted(reservations.byOrder(orderId))) {
            if (!reservation.isActive()) {
                continue;
            }
            StockItem item = stockItems.lockOrEmpty(reservation.getSkuId(), reservation.getProductId(), reservation.getWarehouseId());
            item.unreserve(reservation.getQuantity());
            stockItems.save(item);
            reservation.release(expired);
            reservations.save(reservation);
        }
    }
}
