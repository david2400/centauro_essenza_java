package com.essenza.draco.modules.inventory.application.services.reservation;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Component;

import com.essenza.draco.modules.inventory.application.dto.InventoryMovementDto;
import com.essenza.draco.modules.inventory.application.output.repository.InventoryMovementRepository;
import com.essenza.draco.modules.inventory.domain.model.StockReservation;

/** Reglas compartidas de las reservas: orden de bloqueo y registro en el kardex. */
@Component
public class StockReservationSupport {

    static final String ORDER = "ORDER";
    static final String ORDER_CANCEL = "ORDER_CANCEL";

    private final InventoryMovementRepository movements;

    public StockReservationSupport(InventoryMovementRepository movements) {
        this.movements = movements;
    }

    /** Orden fijo (SKU, bodega) al bloquear varias existencias en la misma transacción. */
    static List<StockReservation> sorted(List<StockReservation> list) {
        List<StockReservation> copy = new ArrayList<>(list);
        copy.sort(Comparator.comparing(StockReservation::getSkuId).thenComparing(StockReservation::getWarehouseId));
        return copy;
    }

    void record(StockReservation reservation, Long from, Long to, String type, String referenceType, String reason) {
        InventoryMovementDto movement = new InventoryMovementDto();
        movement.setProductId(reservation.getProductId());
        movement.setSkuId(reservation.getSkuId());
        movement.setFromWarehouseId(from);
        movement.setToWarehouseId(to);
        movement.setType(type);
        movement.setQuantity(reservation.getQuantity());
        movement.setReason(reason);
        movement.setReferenceType(referenceType);
        movement.setReferenceId(reservation.getOrderId());
        movements.save(movement);
    }
}
