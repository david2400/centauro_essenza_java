package com.essenza.draco.modules.bookings.infrastructure.inbound.scheduling;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.essenza.draco.modules.bookings.application.input.lifecycle.RemindDueBookingsUseCase;

/**
 * Cada {@code essenza.bookings.reminders.interval} (10 min) encola el recordatorio de las citas confirmadas que
 * empiezan dentro de {@code essenza.bookings.remind-before} (24 h). Se apaga con
 * {@code essenza.bookings.reminders.enabled=false}.
 */
@Component
@ConditionalOnProperty(prefix = "essenza.bookings.reminders", name = "enabled", havingValue = "true", matchIfMissing = true)
public class BookingReminderJob {

    private static final Logger log = LoggerFactory.getLogger(BookingReminderJob.class);

    private final RemindDueBookingsUseCase remindDueBookings;
    private final int batch;

    public BookingReminderJob(RemindDueBookingsUseCase remindDueBookings, @Value("${essenza.bookings.reminders.batch:100}") int batch) {
        this.remindDueBookings = remindDueBookings;
        this.batch = batch;
    }

    @Scheduled(fixedDelayString = "${essenza.bookings.reminders.interval:PT10M}",
            initialDelayString = "${essenza.bookings.reminders.initial-delay:PT2M}")
    public void run() {
        int n = remindDueBookings.remind(batch);
        if (n > 0) {
            log.info("Recordatorios de citas encolados: {}", n);
        }
    }
}
