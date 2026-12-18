package com.essenza.draco.modules.bookings.application.input.panel;

import java.time.Instant;

/** Mueve la cita si hay cupo y avisa al comprador. */
public interface RescheduleBookingUseCase {

    void reschedule(long bookingId, Instant startsAt);
}
