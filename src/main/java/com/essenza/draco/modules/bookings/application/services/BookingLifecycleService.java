package com.essenza.draco.modules.bookings.application.services;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.bookings.application.output.BookingStore;
import com.essenza.draco.modules.bookings.application.output.BookingStore.BookingRow;
import com.essenza.draco.shared.common.sales.BookingNotices;

/** Lo que le pasa a una cita sin que nadie la toque: se confirma al pagarse y se recuerda antes de empezar. */
@Service
public class BookingLifecycleService {

    private static final Logger log = LoggerFactory.getLogger(BookingLifecycleService.class);

    private final BookingStore bookings;
    private final BookingNotices hooks;
    private final Clock clock;
    private final Duration remindBefore;

    @Autowired
    public BookingLifecycleService(BookingStore bookings, BookingNotices hooks,
                                   @Value("${essenza.bookings.remind-before:PT24H}") Duration remindBefore) {
        this(bookings, hooks, Clock.systemUTC(), remindBefore);
    }

    public BookingLifecycleService(BookingStore bookings, BookingNotices hooks, Clock clock, Duration remindBefore) {
        this.bookings = bookings;
        this.hooks = hooks;
        this.clock = clock;
        this.remindBefore = remindBefore;
    }

    /** La orden se pagó: sus citas quedan confirmadas (dentro de la transacción del pago). */
    @Transactional
    public void orderPaid(long orderId) {
        int confirmed = bookings.confirmOrder(orderId, clock.instant());
        if (confirmed > 0) {
            log.info("Orden {} pagada: {} cita(s) confirmada(s)", orderId, confirmed);
        }
    }

    /** Encola el recordatorio de las citas confirmadas que empiezan pronto. @return cuántas */
    @Transactional
    public int remind(int limit) {
        Instant now = clock.instant();
        int n = 0;
        for (BookingRow b : bookings.dueReminders(now, now.plus(remindBefore), Math.max(1, limit))) {
            hooks.bookingReminder(b.orderId(), b.id());
            bookings.markReminded(b.id(), now);
            n++;
        }
        return n;
    }
}
