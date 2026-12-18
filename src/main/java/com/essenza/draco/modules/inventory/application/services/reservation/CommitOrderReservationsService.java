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

/** Descuenta del inventario lo reservado por la orden (salida "ORDER" en el kardex). */
@Service
@Transactional(propagation = Propagation.REQUIRED)
public class CommitOrderReservationsService {

    private final StockReservationRepository reservations;
    private final StockItemRepository stockItems;
    private final LegacyStockProjectionPort legacyProjection;
    private final StockReservationSupport support;

    public CommitOrderReservationsService(StockReservationRepository reservations, StockItemRepository stockItems,
                                          LegacyStockProjectionPort legacyProjection, StockReservationSupport support) {
        this.reservations = reservations;
        this.stockItems = stockItems;
        this.legacyProjection = legacyProjection;
        this.support = support;
    }

    public void commitOrder(Long orderId) {
        Set<Long> products = new LinkedHashSet<>();
        for (StockReservation reservation : StockReservationSupport.sorted(reservations.byOrder(orderId))) {
            if (!reservation.isActive() || reservation.getQuantity() == 0) {
                continue;
            }
            StockItem item = stockItems.lockOrEmpty(reservation.getSkuId(), reservation.getProductId(), reservation.getWarehouseId());
            item.commitReserved(reservation.getQuantity());
            stockItems.save(item);
            reservation.commit();
            reservations.save(reservation);
            support.record(reservation, reservation.getWarehouseId(), null, "EXIT", StockReservationSupport.ORDER,
                    "Venta · orden #" + orderId);
            products.add(reservation.getProductId());
        }
        products.forEach(legacyProjection::refresh);
    }
}
