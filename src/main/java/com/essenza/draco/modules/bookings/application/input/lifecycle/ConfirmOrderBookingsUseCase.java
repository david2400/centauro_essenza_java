package com.essenza.draco.modules.bookings.application.input.lifecycle;

/** La orden se pagó: sus citas quedan confirmadas (dentro de la transacción del pago). */
public interface ConfirmOrderBookingsUseCase {

    void orderPaid(long orderId);
}
