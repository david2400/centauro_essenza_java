package com.essenza.draco.modules.bookings.application.services;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.bookings.application.dto.BookingDtos.AvailabilityDto;
import com.essenza.draco.modules.bookings.application.dto.BookingDtos.BookingCheckoutDto;
import com.essenza.draco.modules.bookings.application.dto.BookingDtos.BookRequest;
import com.essenza.draco.modules.bookings.application.dto.BookingDtos.DayDto;
import com.essenza.draco.modules.bookings.application.dto.BookingDtos.LocationDto;
import com.essenza.draco.modules.bookings.application.dto.BookingDtos.OrderBookingDto;
import com.essenza.draco.modules.bookings.application.dto.BookingDtos.ServiceViewDto;
import com.essenza.draco.modules.bookings.application.dto.BookingDtos.SlotDto;
import com.essenza.draco.modules.bookings.application.output.BookingStore;
import com.essenza.draco.modules.bookings.application.output.BookingStore.NewBooking;
import com.essenza.draco.modules.bookings.application.output.ServiceCatalogStore;
import com.essenza.draco.modules.bookings.application.output.ServiceCatalogStore.Location;
import com.essenza.draco.modules.bookings.application.output.ServiceCatalogStore.ServiceProduct;
import com.essenza.draco.modules.bookings.domain.model.BookingRuleViolation;
import com.essenza.draco.modules.bookings.domain.model.ServiceSetup;
import com.essenza.draco.modules.bookings.domain.model.SlotPlanner;
import com.essenza.draco.modules.bookings.domain.model.SlotPlanner.Slot;
import com.essenza.draco.shared.common.sales.StorefrontCheckout;
import com.essenza.draco.shared.common.sales.StorefrontCheckout.Placed;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.exceptions.NotFoundException;

/**
 * Reservar un servicio desde la tienda: el comprador ve los horarios libres, elige uno y paga como cualquier compra
 * (mismo límite de intentos, comprador validado, enlace privado y link de pago), con retiro en la sede del servicio y
 * sin envío. La cita separa el horario mientras se paga ({@code essenza.bookings.hold}) y queda confirmada al pagarse.
 */
@Service
public class StorefrontBookingService {

    static final DateTimeFormatter HOUR = DateTimeFormatter.ofPattern("HH:mm");
    static final DateTimeFormatter WHEN = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final StorefrontCheckout store;
    private final ServiceCatalogStore catalog;
    private final BookingStore bookings;
    private final Clock clock;
    private final ZoneId zone;
    private final Duration hold;

    @Autowired
    public StorefrontBookingService(StorefrontCheckout store, ServiceCatalogStore catalog, BookingStore bookings,
                                    @Value("${essenza.bookings.zone:America/Bogota}") String zone,
                                    @Value("${essenza.bookings.hold:PT30M}") Duration hold) {
        this(store, catalog, bookings, Clock.systemUTC(), ZoneId.of(zone), hold);
    }

    public StorefrontBookingService(StorefrontCheckout store, ServiceCatalogStore catalog, BookingStore bookings, Clock clock, ZoneId zone,
                                    Duration hold) {
        this.store = store;
        this.catalog = catalog;
        this.bookings = bookings;
        this.clock = clock;
        this.zone = zone;
        this.hold = hold;
    }

    @Transactional(readOnly = true)
    public ServiceViewDto service(String slugOrId) {
        store.storeCompany();
        Offered offered = offered(slugOrId);
        return new ServiceViewDto(offered.product().productId(), offered.product().name(), offered.product().slug(),
                offered.product().price(), offered.setup().durationMinutes(), location(offered.location()), offered.setup().leadMinutes(),
                offered.setup().horizonDays(), zone.getId());
    }

    @Transactional(readOnly = true)
    public AvailabilityDto availability(String slugOrId, LocalDate from, Integer days) {
        store.storeCompany();
        Offered offered = offered(slugOrId);
        Instant now = clock.instant();
        int span = days == null ? 7 : Math.max(1, Math.min(days, SlotPlanner.MAX_DAYS));
        LocalDate first = from == null ? LocalDate.ofInstant(now, zone) : from;
        Instant windowStart = first.atStartOfDay(zone).toInstant();
        Instant windowEnd = first.plusDays(span + 1L).atStartOfDay(zone).toInstant();
        var taken = bookings.taken(offered.product().productId(), windowStart, windowEnd, now.minus(hold), null);
        List<DayDto> out = SlotPlanner.plan(offered.setup(), first, span, now, zone, taken).stream()
                .map(d -> new DayDto(d.date(), d.slots().stream().map(StorefrontBookingService::slot).toList())).toList();
        return new AvailabilityDto(zone.getId(), out);
    }

    /** Separa el horario y abre la compra; 409 si alguien lo tomó primero. */
    @Transactional
    public BookingCheckoutDto book(String slugOrId, BookRequest request, String clientKey) {
        long company = store.storeCompany();
        BookingRuleViolation.check(request != null && request.startsAt() != null, "Elige la fecha y la hora de tu cita.");
        ServiceProduct product = catalog.publishedProduct(slugOrId).orElseThrow(StorefrontBookingService::notFound);
        BookingRuleViolation.check(product.skuId() != null, "Este servicio no tiene precio publicado.");
        ServiceSetup setup = catalog.lockSetup(product.productId()).filter(ServiceSetup::active)
                .orElseThrow(StorefrontBookingService::notFound);
        Instant now = clock.instant();
        Instant start = request.startsAt().truncatedTo(ChronoUnit.MINUTES);
        Instant end = start.plus(setup.durationMinutes(), ChronoUnit.MINUTES);
        var taken = bookings.taken(product.productId(), start, end, now.minus(hold), null);
        Slot slot = SlotPlanner.find(setup, request.startsAt(), now, zone, taken)
                .orElseThrow(() -> new ConflictException("Ese horario ya no está disponible. Elige otro."));
        Location location = catalog.location(setup.storeId())
                .orElseThrow(() -> new ConflictException("La sede de este servicio no está disponible."));
        String notes = clip(request.notes(), 500);
        String deliveryNote = "Cita: " + WHEN.format(slot.start().atZone(zone)) + (notes == null ? "" : " · " + notes);

        var b = request.buyer();
        StorefrontCheckout.Buyer buyer = b == null ? null : new StorefrontCheckout.Buyer(b.name(), b.docType(), b.docNumber(), b.email(), b.phone());
        Placed placed = store.pickupOrder(new StorefrontCheckout.PickupOrder(buyer, request.acceptTerms(), request.paymentMethodId(),
                product.skuId(), location.storeId(), LocalDate.ofInstant(slot.start(), zone), deliveryNote, notes), clientKey);
        bookings.insert(new NewBooking(company, product.productId(), product.skuId(), placed.orderId(), placed.purchaseId(), location.storeId(),
                slot.start(), slot.end(), clip(placed.customerName(), 200), notes, now));
        return new BookingCheckoutDto(placed.token(), placed.purchaseNumber(), placed.total(), placed.checkoutUrl());
    }

    /** Citas del pedido (enlace privado). */
    @Transactional(readOnly = true)
    public List<OrderBookingDto> ofOrder(String token, String clientKey) {
        long purchase = store.purchaseFor(token, clientKey);
        return bookings.byPurchase(purchase).stream().map(b -> new OrderBookingDto(b.id(), b.productName(), b.start(), b.end(),
                b.status(), b.storeName() == null ? null : new LocationDto(b.storeName(), b.storeAddress(), b.storeCity()))).toList();
    }

    private record Offered(ServiceProduct product, ServiceSetup setup, Location location) {
    }

    private Offered offered(String slugOrId) {
        ServiceProduct product = catalog.publishedProduct(slugOrId).orElseThrow(StorefrontBookingService::notFound);
        ServiceSetup setup = catalog.setup(product.productId()).filter(ServiceSetup::active).orElseThrow(StorefrontBookingService::notFound);
        Location location = catalog.location(setup.storeId()).orElseThrow(StorefrontBookingService::notFound);
        return new Offered(product, setup, location);
    }

    private static SlotDto slot(Slot s) {
        return new SlotDto(s.start(), s.end(), HOUR.format(s.time()), s.left());
    }

    private static LocationDto location(Location l) {
        return new LocationDto(l.name(), l.address(), l.city());
    }

    private static NotFoundException notFound() {
        return new NotFoundException("Este servicio no se puede reservar en línea.");
    }

    private static String clip(String value, int max) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String s = value.strip().replaceAll("\\s+", " ");
        return s.length() <= max ? s : s.substring(0, max);
    }
}
