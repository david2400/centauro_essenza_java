package com.essenza.draco.modules.inventory.application.services.reservation;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;

import com.essenza.draco.shared.common.inventory.StockReservations;

/**
 * Reservas de stock para órdenes. Fachada de compatibilidad: la lógica vive en los
 * servicios por operación de este paquete. Se une a la transacción de ventas: si algo
 * falla (p. ej. falta stock), se revierte todo, incluida la línea de la orden.
 */
@Service
public class StockReservationServiceImpl implements StockReservations {

    private final ReserveLineService reserveLine;
    private final CommitOrderReservationsService commitOrder;
    private final ReleaseOrderReservationsService releaseOrder;
    private final RestockOrderReservationsService restockOrder;
    private final FindOrderReservationsService findReservations;

    public StockReservationServiceImpl(ReserveLineService reserveLine, CommitOrderReservationsService commitOrder,
                                       ReleaseOrderReservationsService releaseOrder,
                                       RestockOrderReservationsService restockOrder,
                                       FindOrderReservationsService findReservations) {
        this.reserveLine = reserveLine;
        this.commitOrder = commitOrder;
        this.releaseOrder = releaseOrder;
        this.restockOrder = restockOrder;
        this.findReservations = findReservations;
    }

    @Override
    public void reserveLine(Long orderId, Long lineId, Long productId, Long skuId, int quantity, Instant expiresAt) {
        reserveLine.reserveLine(orderId, lineId, productId, skuId, quantity, expiresAt);
    }

    @Override
    public void reserveLine(Long orderId, Long lineId, Long productId, Long skuId, int quantity, Instant expiresAt,
                            Long warehouseId) {
        reserveLine.reserveLine(orderId, lineId, productId, skuId, quantity, expiresAt, warehouseId);
    }

    @Override
    public void commitOrder(Long orderId) {
        commitOrder.commitOrder(orderId);
    }

    @Override
    public void releaseOrder(Long orderId, boolean expired) {
        releaseOrder.releaseOrder(orderId, expired);
    }

    @Override
    public void restockOrder(Long orderId) {
        restockOrder.restockOrder(orderId);
    }

    @Override
    public List<ReservationLine> reservations(Long orderId) {
        return findReservations.reservations(orderId);
    }
}
