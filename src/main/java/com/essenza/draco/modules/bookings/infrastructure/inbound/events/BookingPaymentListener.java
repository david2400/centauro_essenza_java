package com.essenza.draco.modules.bookings.infrastructure.inbound.events;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.essenza.draco.modules.bookings.application.input.lifecycle.ConfirmOrderBookingsUseCase;
import com.essenza.draco.shared.common.sales.OrderPaidEvent;

/** Confirma las citas de la orden dentro de la transacción del pago: si el pago se revierte, la cita sigue pendiente. */
@Component
public class BookingPaymentListener {

    private final ConfirmOrderBookingsUseCase confirmOrderBookings;

    public BookingPaymentListener(ConfirmOrderBookingsUseCase confirmOrderBookings) {
        this.confirmOrderBookings = confirmOrderBookings;
    }

    @TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT, fallbackExecution = true)
    public void onOrderPaid(OrderPaidEvent event) {
        if (event.orderId() != null) {
            confirmOrderBookings.orderPaid(event.orderId());
        }
    }
}
