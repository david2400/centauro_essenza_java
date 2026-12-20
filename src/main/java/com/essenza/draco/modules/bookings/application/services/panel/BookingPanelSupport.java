package com.essenza.draco.modules.bookings.application.services.panel;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.essenza.draco.modules.bookings.domain.dto.BookingDtos.SetupDto;
import com.essenza.draco.modules.bookings.domain.dto.BookingDtos.WindowDto;
import com.essenza.draco.modules.bookings.application.output.repository.BookingStore.BookingRow;
import com.essenza.draco.modules.bookings.application.output.repository.ServiceCatalogStore;
import com.essenza.draco.modules.bookings.application.output.repository.ServiceCatalogStore.ServiceProduct;
import com.essenza.draco.modules.bookings.domain.model.BookingRuleViolation;
import com.essenza.draco.modules.bookings.domain.model.BookingStatus;
import com.essenza.draco.modules.bookings.domain.model.ServiceSetup;
import com.essenza.draco.shared.exceptions.NotFoundException;
import com.essenza.draco.shared.security.ActorProvider;

/** Permisos, reloj y armado de la agenda compartidos por las operaciones del panel de citas. */
@Component
public class BookingPanelSupport {

    static final String SALES_MANAGE = "VENTAS.GESTIONAR";
    static final String SALES_VIEW = "VENTAS.VER";
    static final int MAX_AGENDA_DAYS = 62;

    private final ServiceCatalogStore catalog;
    private final ActorProvider actors;
    private final Clock clock;
    private final Duration hold;

    @Autowired
    public BookingPanelSupport(ServiceCatalogStore catalog, ActorProvider actors,
                               @Value("${essenza.bookings.hold:PT30M}") Duration hold) {
        this(catalog, actors, Clock.systemUTC(), hold);
    }

    public BookingPanelSupport(ServiceCatalogStore catalog, ActorProvider actors, Clock clock, Duration hold) {
        this.catalog = catalog;
        this.actors = actors;
        this.clock = clock;
        this.hold = hold;
    }

    ActorProvider actors() {
        return actors;
    }

    Clock clock() {
        return clock;
    }

    Duration hold() {
        return hold;
    }

    ServiceProduct product(long productId) {
        return catalog.product(productId).orElseThrow(() -> new NotFoundException("No se encontró el producto " + productId + "."));
    }

    static boolean blocks(BookingRow r, Instant heldSince) {
        BookingStatus status = BookingStatus.parse(r.status());
        if (!status.holdsSlot() || "CANCELLED".equals(r.orderState())) {
            return false;
        }
        return status != BookingStatus.PENDING_PAYMENT || r.createdAt().isAfter(heldSince);
    }

    static SetupDto dto(ServiceProduct p, ServiceSetup s) {
        return new SetupDto(p.productId(), p.name(), true, s.active(), s.durationMinutes(), s.bufferMinutes(), s.capacity(),
                s.leadMinutes(), s.horizonDays(), s.storeId(), s.weekly().stream()
                .map(w -> new WindowDto(w.day().getValue(), w.start().toString(), w.end().toString())).toList(),
                List.copyOf(s.blackouts()));
    }

    static List<ServiceSetup.Window> windows(List<WindowDto> weekly) {
        List<ServiceSetup.Window> out = new ArrayList<>();
        for (WindowDto w : weekly == null ? List.<WindowDto>of() : weekly) {
            BookingRuleViolation.check(w != null && w.day() >= 1 && w.day() <= 7, "El día de la franja va de 1 (lunes) a 7 (domingo).");
            out.add(new ServiceSetup.Window(DayOfWeek.of(w.day()), time(w.start()), time(w.end())));
        }
        return out;
    }

    static LocalTime time(String value) {
        try {
            return LocalTime.parse(value == null ? "" : value.strip()).truncatedTo(ChronoUnit.MINUTES);
        } catch (DateTimeParseException ex) {
            throw new BookingRuleViolation("Hora no válida: " + value + " (usa HH:mm).");
        }
    }

    static int or(Integer value, int fallback) {
        return value == null ? fallback : value;
    }

    static NotFoundException notFound(long bookingId) {
        return new NotFoundException("No se encontró la cita " + bookingId + ".");
    }
}
