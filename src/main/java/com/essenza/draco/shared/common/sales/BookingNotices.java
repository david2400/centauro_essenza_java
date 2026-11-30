package com.essenza.draco.shared.common.sales;

import java.time.Instant;

/** Avisos al comprador sobre sus citas (correo y bandeja en centauro_cliente). Lo implementa ventas; nunca lanza. */
public interface BookingNotices {

    /** La cita {@code bookingId} de la orden empieza pronto. */
    void bookingReminder(long orderId, long bookingId);

    /** La tienda movió la cita a {@code startsAt}. */
    void bookingRescheduled(long orderId, long bookingId, Instant startsAt);
}
