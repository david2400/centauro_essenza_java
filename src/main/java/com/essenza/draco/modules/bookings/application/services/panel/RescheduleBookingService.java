package com.essenza.draco.modules.bookings.application.services.panel;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.bookings.application.input.panel.RescheduleBookingUseCase;
import com.essenza.draco.modules.bookings.application.output.repository.BookingStore;
import com.essenza.draco.modules.bookings.application.output.repository.BookingStore.BookingRow;
import com.essenza.draco.modules.bookings.application.output.repository.ServiceCatalogStore;
import com.essenza.draco.modules.bookings.domain.model.BookingRuleViolation;
import com.essenza.draco.modules.bookings.domain.model.BookingStatus;
import com.essenza.draco.modules.bookings.domain.model.ServiceSetup;
import com.essenza.draco.modules.bookings.domain.model.SlotPlanner;
import com.essenza.draco.shared.common.sales.BookingNotices;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.security.RequestActor;

/** Mueve la cita (misma duración) si hay cupo, y avisa al comprador. VENTAS.GESTIONAR. */
@Service
@Transactional
public class RescheduleBookingService implements RescheduleBookingUseCase {

    private final ServiceCatalogStore catalog;
    private final BookingStore bookings;
    private final BookingNotices hooks;
    private final BookingPanelSupport support;

    public RescheduleBookingService(ServiceCatalogStore catalog, BookingStore bookings, BookingNotices hooks,
                                    BookingPanelSupport support) {
        this.catalog = catalog;
        this.bookings = bookings;
        this.hooks = hooks;
        this.support = support;
    }

    @Override
    public void reschedule(long bookingId, Instant startsAt) {
        RequestActor actor = support.actors().current().require(BookingPanelSupport.SALES_MANAGE);
        BookingRuleViolation.check(startsAt != null, "Elige el nuevo horario.");
        BookingRow row = bookings.lock(actor.companyId(), bookingId).orElseThrow(() -> BookingPanelSupport.notFound(bookingId));
        if (!BookingStatus.parse(row.status()).reschedulable()) {
            throw new ConflictException("Solo se mueven citas pendientes de pago o confirmadas.");
        }
        Instant now = support.clock().instant();
        Instant start = startsAt.truncatedTo(ChronoUnit.MINUTES);
        BookingRuleViolation.check(start.isAfter(now), "El nuevo horario debe ser futuro.");
        Instant end = start.plus(Duration.between(row.start(), row.end()));
        ServiceSetup setup = catalog.lockSetup(row.productId()).orElseThrow(() -> BookingPanelSupport.notFound(bookingId));
        if (SlotPlanner.left(setup.capacity(), start, end,
                bookings.taken(row.productId(), start, end, now.minus(support.hold()), bookingId)) == 0) {
            throw new ConflictException("No hay cupo en ese horario.");
        }
        bookings.reschedule(bookingId, start, end, actor.displayName(), now);
        hooks.bookingRescheduled(row.orderId(), bookingId, start);
    }
}
