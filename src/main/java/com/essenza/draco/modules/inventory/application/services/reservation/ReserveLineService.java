package com.essenza.draco.modules.inventory.application.services.reservation;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.inventory.application.output.repository.MainWarehousePort;
import com.essenza.draco.modules.inventory.application.output.repository.StockItemRepository;
import com.essenza.draco.modules.inventory.application.output.repository.StockReservationRepository;
import com.essenza.draco.modules.inventory.domain.model.StockItem;
import com.essenza.draco.modules.inventory.domain.model.StockReservation;
import com.essenza.draco.shared.common.bookings.ServiceProducts;
import com.essenza.draco.shared.exceptions.ConflictException;

/**
 * Reserva el stock de una línea de orden. Se une a la transacción de ventas: si algo
 * falla (p. ej. falta stock), se revierte todo, incluida la línea de la orden.
 */
@Service
@Transactional(propagation = Propagation.REQUIRED)
public class ReserveLineService {

    private final StockReservationRepository reservations;
    private final StockItemRepository stockItems;
    private final MainWarehousePort mainWarehouse;
    private ServiceProducts services;

    public ReserveLineService(StockReservationRepository reservations, StockItemRepository stockItems,
                              MainWarehousePort mainWarehouse) {
        this.reservations = reservations;
        this.stockItems = stockItems;
        this.mainWarehouse = mainWarehouse;
    }

    /** Servicios con agenda (opcional): no llevan inventario. */
    @Autowired(required = false)
    public void setServices(ServiceProducts services) {
        this.services = services;
    }

    public void reserveLine(Long orderId, Long lineId, Long productId, Long skuId, int quantity, Instant expiresAt) {
        reserveLine(orderId, lineId, productId, skuId, quantity, expiresAt, null);
    }

    public void reserveLine(Long orderId, Long lineId, Long productId, Long skuId, int quantity, Instant expiresAt,
                            Long warehouseId) {
        if (quantity < 0) {
            throw new IllegalArgumentException("La cantidad no puede ser negativa");
        }
        if (services != null && productId != null && services.isService(productId)) {
            return; // Un servicio no reserva stock: su cupo lo lleva la agenda.
        }
        List<StockReservation> active = new ArrayList<>(reservations.activeByLine(lineId));
        // Si cambió el SKU de la línea, se libera todo lo anterior y se reserva el nuevo.
        if (active.stream().anyMatch(reservation -> !Objects.equals(reservation.getSkuId(), skuId))) {
            for (StockReservation reservation : active) {
                unreserve(reservation, reservation.getQuantity());
            }
            active.clear();
        }
        int current = active.stream().mapToInt(StockReservation::getQuantity).sum();
        if (quantity > current) {
            allocate(orderId, lineId, productId, skuId, quantity - current, expiresAt, active, warehouseId);
        } else if (quantity < current) {
            int remaining = current - quantity;
            // Se libera primero lo último que se reservó (las bodegas secundarias).
            active.sort(Comparator.comparing(StockReservation::getId, Comparator.nullsLast(Comparator.reverseOrder())));
            for (StockReservation reservation : active) {
                if (remaining == 0) {
                    break;
                }
                int units = Math.min(remaining, reservation.getQuantity());
                unreserve(reservation, units);
                remaining -= units;
            }
        }
        for (StockReservation reservation : reservations.activeByLine(lineId)) {
            reservation.extendUntil(expiresAt);
            reservations.save(reservation);
        }
    }

    private void allocate(Long orderId, Long lineId, Long productId, Long skuId, int units, Instant expiresAt,
                          List<StockReservation> active, Long onlyWarehouse) {
        Long main = mainWarehouse.mainWarehouseId();
        // Bloqueo en orden fijo (por bodega) para evitar interbloqueos; luego se elige principal primero.
        List<StockItem> items = new ArrayList<>(stockItems.lockAllForSku(skuId));
        if (onlyWarehouse != null) {
            // Venta de mostrador: solo la bodega del punto de venta.
            items.removeIf(item -> !Objects.equals(item.getWarehouseId(), onlyWarehouse));
        }
        int available = items.stream().mapToInt(StockItem::available).sum();
        if (available < units) {
            throw new ConflictException("Stock insuficiente para el SKU " + skuId
                    + (onlyWarehouse != null ? " en la bodega del punto de venta" : "") + ": disponibles " + available
                    + ", se necesitan " + units + " más.");
        }
        items.sort(Comparator.comparing((StockItem item) -> !Objects.equals(item.getWarehouseId(), main))
                .thenComparing(Comparator.comparingInt(StockItem::available).reversed())
                .thenComparing(StockItem::getWarehouseId));
        int remaining = units;
        for (StockItem item : items) {
            if (remaining == 0) {
                break;
            }
            int take = Math.min(remaining, item.available());
            if (take <= 0) {
                continue;
            }
            item.reserve(take);
            stockItems.save(item);
            Optional<StockReservation> existing = active.stream()
                    .filter(reservation -> Objects.equals(reservation.getWarehouseId(), item.getWarehouseId()))
                    .findFirst();
            if (existing.isPresent()) {
                existing.get().increase(take);
                reservations.save(existing.get());
            } else {
                active.add(reservations.save(StockReservation.open(orderId, lineId, skuId, productId,
                        item.getWarehouseId(), take, expiresAt)));
            }
            remaining -= take;
        }
    }

    private void unreserve(StockReservation reservation, int units) {
        StockItem item = stockItems.lockOrEmpty(reservation.getSkuId(), reservation.getProductId(), reservation.getWarehouseId());
        item.unreserve(units);
        stockItems.save(item);
        reservation.decrease(units);
        reservations.save(reservation);
    }
}
