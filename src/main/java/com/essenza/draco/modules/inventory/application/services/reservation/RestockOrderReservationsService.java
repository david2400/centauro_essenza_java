package com.essenza.draco.modules.inventory.application.services.reservation;

import java.util.LinkedHashSet;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.inventory.application.output.repository.LegacyStockProjectionPort;
import com.essenza.draco.modules.inventory.application.output.repository.StockItemRepository;
import com.essenza.draco.modules.inventory.application.output.repository.StockReservationRepository;
import com.essenza.draco.modules.inventory.domain.model.StockItem;
import com.essenza.draco.modules.inventory.domain.model.StockReservation;

/** Devuelve al inventario lo descontado por una orden pagada que se cancela (entrada "ORDER_CANCEL"). */
@Service
@Transactional(propagation = Propagation.REQUIRED)
public class RestockOrderReservationsService {

    private final StockReservationRepository reservations;
    private final StockItemRepository stockItems;
    private final LegacyStockProjectionPort legacyProjection;
    private final StockReservationSupport support;

    public RestockOrderReservationsService(StockReservationRepository reservations, StockItemRepository stockItems,
                                           LegacyStockProjectionPort legacyProjection, StockReservationSupport support) {
        this.reservations = reservations;
        this.stockItems = stockItems;
        this.legacyProjection = legacyProjection;
        this.support = support;
    }

    public void restockOrder(Long orderId) {
        Set<Long> products = new LinkedHashSet<>();
        for (StockReservation reservation : StockReservationSupport.sorted(reservations.byOrder(orderId))) {
            if (reservation.getStatus() != StockReservation.Status.COMMITTED || reservation.getQuantity() == 0) {
                continue;
            }
            StockItem item = stockItems.lockOrEmpty(reservation.getSkuId(), reservation.getProductId(), reservation.getWarehouseId());
            item.receive(reservation.getQuantity());
            stockItems.save(item);
            reservation.markReturned();
            reservations.save(reservation);
            support.record(reservation, null, reservation.getWarehouseId(), "ENTRY", StockReservationSupport.ORDER_CANCEL,
                    "Cancelación · orden #" + orderId);
            products.add(reservation.getProductId());
        }
        products.forEach(legacyProjection::refresh);
    }
}
