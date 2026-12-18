package com.essenza.draco.modules.bookings.application.input.panel;

/** ATTENDED, NO_SHOW o CANCELLED (cancelar la cita no reembolsa: eso va por la orden). */
public interface ChangeBookingStatusUseCase {

    void changeStatus(long bookingId, String status);
}
