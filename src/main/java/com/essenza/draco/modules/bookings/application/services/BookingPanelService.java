package com.essenza.draco.modules.bookings.application.services;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.bookings.application.dto.BookingDtos.AgendaItemDto;
import com.essenza.draco.modules.bookings.application.dto.BookingDtos.SaveSetupRequest;
import com.essenza.draco.modules.bookings.application.dto.BookingDtos.SetupDto;
import com.essenza.draco.modules.bookings.application.dto.BookingDtos.WindowDto;
import com.essenza.draco.modules.bookings.application.output.BookingStore;
import com.essenza.draco.modules.bookings.application.output.BookingStore.BookingRow;
import com.essenza.draco.modules.bookings.application.output.ServiceCatalogStore;
import com.essenza.draco.modules.bookings.application.output.ServiceCatalogStore.ServiceProduct;
import com.essenza.draco.modules.bookings.domain.model.BookingRuleViolation;
import com.essenza.draco.modules.bookings.domain.model.BookingStatus;
import com.essenza.draco.modules.bookings.domain.model.ServiceSetup;
import com.essenza.draco.modules.bookings.domain.model.SlotPlanner;
import com.essenza.draco.modules.bookings.domain.model.SlotPlanner.Taken;
import com.essenza.draco.shared.common.sales.BookingNotices;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.exceptions.NotFoundException;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/**
 * Panel de servicios con agenda: configurar la agenda de cada servicio y llevar las citas (atendida, no asistió,
 * cancelada o moverla de horario; al moverla se avisa al comprador). VENTAS.VER para leer, VENTAS.GESTIONAR para cambiar.
 */
@Service
public class BookingPanelService {

    static final String SALES_MANAGE = "VENTAS.GESTIONAR";
    static final String SALES_VIEW = "VENTAS.VER";
    static final int MAX_AGENDA_DAYS = 62;

    private final ServiceCatalogStore catalog;
    private final BookingStore bookings;
    private final BookingNotices hooks;
    private final ActorProvider actors;
    private final Clock clock;
    private final Duration hold;

    @Autowired
    public BookingPanelService(ServiceCatalogStore catalog, BookingStore bookings, BookingNotices hooks, ActorProvider actors,
                               @Value("${essenza.bookings.hold:PT30M}") Duration hold) {
        this(catalog, bookings, hooks, actors, Clock.systemUTC(), hold);
    }

    public BookingPanelService(ServiceCatalogStore catalog, BookingStore bookings, BookingNotices hooks, ActorProvider actors,
                               Clock clock, Duration hold) {
        this.catalog = catalog;
        this.bookings = bookings;
        this.hooks = hooks;
        this.actors = actors;
        this.clock = clock;
        this.hold = hold;
    }

    // ── Agenda del servicio ───────────────────────────────────────────────

    @Transactional(readOnly = true)
    public SetupDto setup(long productId) {
        actors.current().requireAny(SALES_VIEW, SALES_MANAGE);
        ServiceProduct product = product(productId);
        return catalog.setup(productId).map(s -> dto(product, s))
                .orElseGet(() -> new SetupDto(productId, product.name(), false, false, 60, 0, 1, 120, 30, null, List.of(), List.of()));
    }

    @Transactional
    public SetupDto saveSetup(long productId, SaveSetupRequest request) {
        RequestActor actor = actors.current().require(SALES_MANAGE);
        ServiceProduct product = product(productId);
        BookingRuleViolation.check(request != null, "Faltan los datos de la agenda.");
        ServiceSetup setup = ServiceSetup.of(or(request.durationMinutes(), 60), or(request.bufferMinutes(), 0), or(request.capacity(), 1),
                or(request.leadMinutes(), 120), or(request.horizonDays(), 30), request.storeId(), Boolean.TRUE.equals(request.active()),
                windows(request.weekly()), request.blackouts());
        catalog.location(setup.storeId())
                .orElseThrow(() -> new BookingRuleViolation("La sede " + setup.storeId() + " no existe o está inactiva."));
        catalog.saveSetup(productId, setup, actor.displayName(), clock.instant());
        return dto(product, setup);
    }

    // ── Citas ─────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<AgendaItemDto> agenda(Instant from, Instant to, Long productId) {
        RequestActor actor = actors.current().requireAny(SALES_VIEW, SALES_MANAGE);
        BookingRuleViolation.check(from != null && to != null && to.isAfter(from), "Indica el rango de fechas.");
        BookingRuleViolation.check(Duration.between(from, to).toDays() <= MAX_AGENDA_DAYS,
                "La agenda se consulta de a " + MAX_AGENDA_DAYS + " días.");
        List<BookingRow> rows = bookings.agenda(actor.companyId(), from, to, productId);
        Map<Long, Integer> capacity = new HashMap<>();
        Instant heldSince = clock.instant().minus(hold);
        return rows.stream().map(r -> {
            int cap = capacity.computeIfAbsent(r.productId(), id -> catalog.setup(id).map(ServiceSetup::capacity).orElse(1));
            boolean blocks = blocks(r, heldSince);
            List<Taken> others = rows.stream().filter(o -> o.id() != r.id() && o.productId() == r.productId() && blocks(o, heldSince))
                    .map(o -> new Taken(o.start(), o.end())).toList();
            boolean overbooked = blocks && SlotPlanner.left(cap, r.start(), r.end(), others) == 0;
            return new AgendaItemDto(r.id(), r.productId(), r.productName(), r.start(), r.end(), r.status(), r.customerName(), r.notes(),
                    r.orderNumber(), r.purchaseNumber(), r.orderState(), r.storeName(), overbooked);
        }).toList();
    }

    @Transactional
    public void changeStatus(long bookingId, String status) {
        RequestActor actor = actors.current().require(SALES_MANAGE);
        BookingRow row = bookings.lock(actor.companyId(), bookingId).orElseThrow(() -> notFound(bookingId));
        BookingStatus current = BookingStatus.parse(row.status());
        BookingStatus target = BookingStatus.parse(status);
        if (!current.canMoveTo(target)) {
            throw new ConflictException("La cita está " + current + ": no se puede marcar " + target + ".");
        }
        if ((target == BookingStatus.ATTENDED || target == BookingStatus.NO_SHOW) && row.start().isAfter(clock.instant())) {
            throw new BookingRuleViolation("La cita aún no ha empezado.");
        }
        bookings.setStatus(bookingId, target.name(), actor.displayName(), clock.instant());
    }

    /** Mueve la cita (misma duración) si hay cupo, y avisa al comprador. */
    @Transactional
    public void reschedule(long bookingId, Instant startsAt) {
        RequestActor actor = actors.current().require(SALES_MANAGE);
        BookingRuleViolation.check(startsAt != null, "Elige el nuevo horario.");
        BookingRow row = bookings.lock(actor.companyId(), bookingId).orElseThrow(() -> notFound(bookingId));
        if (!BookingStatus.parse(row.status()).reschedulable()) {
            throw new ConflictException("Solo se mueven citas pendientes de pago o confirmadas.");
        }
        Instant now = clock.instant();
        Instant start = startsAt.truncatedTo(ChronoUnit.MINUTES);
        BookingRuleViolation.check(start.isAfter(now), "El nuevo horario debe ser futuro.");
        Instant end = start.plus(Duration.between(row.start(), row.end()));
        ServiceSetup setup = catalog.lockSetup(row.productId()).orElseThrow(() -> notFound(bookingId));
        if (SlotPlanner.left(setup.capacity(), start, end, bookings.taken(row.productId(), start, end, now.minus(hold), bookingId)) == 0) {
            throw new ConflictException("No hay cupo en ese horario.");
        }
        bookings.reschedule(bookingId, start, end, actor.displayName(), now);
        hooks.bookingRescheduled(row.orderId(), bookingId, start);
    }

    // ── Apoyo ─────────────────────────────────────────────────────────────

    private static boolean blocks(BookingRow r, Instant heldSince) {
        BookingStatus status = BookingStatus.parse(r.status());
        if (!status.holdsSlot() || "CANCELLED".equals(r.orderState())) {
            return false;
        }
        return status != BookingStatus.PENDING_PAYMENT || r.createdAt().isAfter(heldSince);
    }

    private ServiceProduct product(long productId) {
        return catalog.product(productId).orElseThrow(() -> new NotFoundException("No se encontró el producto " + productId + "."));
    }

    private static SetupDto dto(ServiceProduct p, ServiceSetup s) {
        return new SetupDto(p.productId(), p.name(), true, s.active(), s.durationMinutes(), s.bufferMinutes(), s.capacity(),
                s.leadMinutes(), s.horizonDays(), s.storeId(), s.weekly().stream()
                .map(w -> new WindowDto(w.day().getValue(), w.start().toString(), w.end().toString())).toList(),
                List.copyOf(s.blackouts()));
    }

    private static List<ServiceSetup.Window> windows(List<WindowDto> weekly) {
        List<ServiceSetup.Window> out = new ArrayList<>();
        for (WindowDto w : weekly == null ? List.<WindowDto>of() : weekly) {
            BookingRuleViolation.check(w != null && w.day() >= 1 && w.day() <= 7, "El día de la franja va de 1 (lunes) a 7 (domingo).");
            out.add(new ServiceSetup.Window(DayOfWeek.of(w.day()), time(w.start()), time(w.end())));
        }
        return out;
    }

    private static LocalTime time(String value) {
        try {
            return LocalTime.parse(value == null ? "" : value.strip()).truncatedTo(ChronoUnit.MINUTES);
        } catch (DateTimeParseException ex) {
            throw new BookingRuleViolation("Hora no válida: " + value + " (usa HH:mm).");
        }
    }

    private static int or(Integer value, int fallback) {
        return value == null ? fallback : value;
    }

    private static NotFoundException notFound(long bookingId) {
        return new NotFoundException("No se encontró la cita " + bookingId + ".");
    }
}
