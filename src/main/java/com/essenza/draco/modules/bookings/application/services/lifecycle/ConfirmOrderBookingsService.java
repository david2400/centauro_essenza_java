package com.essenza.draco.modules.bookings.application.services.lifecycle;

import java.time.Clock;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.bookings.application.input.lifecycle.ConfirmOrderBookingsUseCase;
import com.essenza.draco.modules.bookings.application.output.repository.BookingStore;

/** La orden se pagó: sus citas quedan confirmadas (dentro de la transacción del pago). */
@Service
@Transactional
public class ConfirmOrderBookingsService implements ConfirmOrderBookingsUseCase {

    private static final Logger log = LoggerFactory.getLogger(ConfirmOrderBookingsService.class);

    private final BookingStore bookings;
    private final Clock clock;

    @Autowired
    public ConfirmOrderBookingsService(BookingStore bookings) {
        this(bookings, Clock.systemUTC());
    }

    public ConfirmOrderBookingsService(BookingStore bookings, Clock clock) {
        this.bookings = bookings;
        this.clock = clock;
    }

    @Override
    public void orderPaid(long orderId) {
        int confirmed = bookings.confirmOrder(orderId, clock.instant());
        if (confirmed > 0) {
            log.info("Orden {} pagada: {} cita(s) confirmada(s)", orderId, confirmed);
        }
    }
}
