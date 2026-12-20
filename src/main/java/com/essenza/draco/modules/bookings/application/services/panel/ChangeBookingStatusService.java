package com.essenza.draco.modules.bookings.application.services.panel;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.bookings.application.input.panel.ChangeBookingStatusUseCase;
import com.essenza.draco.modules.bookings.application.output.repository.BookingStore;
import com.essenza.draco.modules.bookings.application.output.repository.BookingStore.BookingRow;
import com.essenza.draco.modules.bookings.domain.model.BookingRuleViolation;
import com.essenza.draco.modules.bookings.domain.model.BookingStatus;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.security.RequestActor;

/** ATTENDED, NO_SHOW o CANCELLED (cancelar la cita no reembolsa: eso va por la orden). VENTAS.GESTIONAR. */
@Service
@Transactional
public class ChangeBookingStatusService implements ChangeBookingStatusUseCase {

    private final BookingStore bookings;
    private final BookingPanelSupport support;

    public ChangeBookingStatusService(BookingStore bookings, BookingPanelSupport support) {
        this.bookings = bookings;
        this.support = support;
    }

    @Override
    public void changeStatus(long bookingId, String status) {
        RequestActor actor = support.actors().current().require(BookingPanelSupport.SALES_MANAGE);
        BookingRow row = bookings.lock(actor.companyId(), bookingId).orElseThrow(() -> BookingPanelSupport.notFound(bookingId));
        BookingStatus current = BookingStatus.parse(row.status());
        BookingStatus target = BookingStatus.parse(status);
        if (!current.canMoveTo(target)) {
            throw new ConflictException("La cita está " + current + ": no se puede marcar " + target + ".");
        }
        if ((target == BookingStatus.ATTENDED || target == BookingStatus.NO_SHOW) && row.start().isAfter(support.clock().instant())) {
            throw new BookingRuleViolation("La cita aún no ha empezado.");
        }
        bookings.setStatus(bookingId, target.name(), actor.displayName(), support.clock().instant());
    }
}
