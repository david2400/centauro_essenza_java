package com.essenza.draco.modules.bookings.application.input.lifecycle;

/** Encola el recordatorio de las citas confirmadas que empiezan pronto. */
public interface RemindDueBookingsUseCase {

    /** @return cuántos recordatorios se encolaron */
    int remind(int limit);
}
