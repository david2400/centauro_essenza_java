package com.essenza.draco.modules.bookings.application.services.lifecycle;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.bookings.application.input.lifecycle.RemindDueBookingsUseCase;
import com.essenza.draco.modules.bookings.application.output.repository.BookingStore;
import com.essenza.draco.modules.bookings.application.output.repository.BookingStore.BookingRow;
import com.essenza.draco.shared.common.sales.BookingNotices;

/** Encola el recordatorio de las citas confirmadas que empiezan pronto. */
@Service
@Transactional
public class RemindDueBookingsService implements RemindDueBookingsUseCase {

    private final BookingStore bookings;
    private final BookingNotices hooks;
    private final Clock clock;
    private final Duration remindBefore;

    @Autowired
    public RemindDueBookingsService(BookingStore bookings, BookingNotices hooks,
                                    @Value("${essenza.bookings.remind-before:PT24H}") Duration remindBefore) {
        this(bookings, hooks, Clock.systemUTC(), remindBefore);
    }

    public RemindDueBookingsService(BookingStore bookings, BookingNotices hooks, Clock clock, Duration remindBefore) {
        this.bookings = bookings;
        this.hooks = hooks;
        this.clock = clock;
        this.remindBefore = remindBefore;
    }

    @Override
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
