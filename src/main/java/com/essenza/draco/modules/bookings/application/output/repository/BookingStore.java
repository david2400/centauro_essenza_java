package com.essenza.draco.modules.bookings.application.output.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import com.essenza.draco.modules.bookings.domain.model.SlotPlanner.Taken;

/** Citas ({@code service_bookings}), cada una atada a la orden con la que se paga. */
public interface BookingStore {

    /**
     * Citas del servicio que ocupan cupo entre {@code from} y {@code to}: las confirmadas (o ya atendidas) y las que
     * esperan pago creadas desde {@code heldSince}; nunca las de órdenes canceladas. {@code except}: una cita a ignorar.
     */
    List<Taken> taken(long productId, Instant from, Instant to, Instant heldSince, Long except);

    long insert(NewBooking booking);

    /** Las citas de la orden que esperaban pago quedan confirmadas. @return cuántas */
    int confirmOrder(long orderId, Instant at);

    List<BookingRow> byPurchase(long purchaseId);

    List<BookingRow> agenda(long companyId, Instant from, Instant to, Long productId);

    Optional<BookingRow> lock(long companyId, long bookingId);

    void setStatus(long bookingId, String status, String actor, Instant at);

    /** Mueve la cita y deja pendiente el recordatorio. */
    void reschedule(long bookingId, Instant start, Instant end, String actor, Instant at);

    /** Confirmadas que empiezan entre {@code from} y {@code to} sin recordatorio enviado. */
    List<BookingRow> dueReminders(Instant from, Instant to, int limit);

    void markReminded(long bookingId, Instant at);

    record NewBooking(long companyId, long productId, Long skuId, long orderId, long purchaseId, long storeId, Instant start,
                      Instant end, String customerName, String notes, Instant at) {
    }

    record BookingRow(long id, long productId, String productName, long orderId, String orderNumber, String orderState,
                      String purchaseNumber, Long storeId, String storeName, String storeAddress, String storeCity, Instant start,
                      Instant end, String status, String customerName, String notes, Instant createdAt) {
    }
}
