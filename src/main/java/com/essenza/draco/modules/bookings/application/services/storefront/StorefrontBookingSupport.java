package com.essenza.draco.modules.bookings.application.services.storefront;

import java.time.Clock;
import java.time.Duration;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.essenza.draco.modules.bookings.domain.dto.BookingDtos.LocationDto;
import com.essenza.draco.modules.bookings.domain.dto.BookingDtos.SlotDto;
import com.essenza.draco.modules.bookings.application.output.repository.ServiceCatalogStore;
import com.essenza.draco.modules.bookings.application.output.repository.ServiceCatalogStore.Location;
import com.essenza.draco.modules.bookings.application.output.repository.ServiceCatalogStore.ServiceProduct;
import com.essenza.draco.modules.bookings.domain.model.ServiceSetup;
import com.essenza.draco.modules.bookings.domain.model.SlotPlanner.Slot;
import com.essenza.draco.shared.exceptions.NotFoundException;

/** Reloj, zona y retención compartidos por las operaciones de reserva en tienda, con el armado de la oferta. */
@Component
public class StorefrontBookingSupport {

    static final DateTimeFormatter HOUR = DateTimeFormatter.ofPattern("HH:mm");
    static final DateTimeFormatter WHEN = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final ServiceCatalogStore catalog;
    private final Clock clock;
    private final ZoneId zone;
    private final Duration hold;

    @Autowired
    public StorefrontBookingSupport(ServiceCatalogStore catalog,
                                    @Value("${essenza.bookings.zone:America/Bogota}") String zone,
                                    @Value("${essenza.bookings.hold:PT30M}") Duration hold) {
        this(catalog, Clock.systemUTC(), ZoneId.of(zone), hold);
    }

    public StorefrontBookingSupport(ServiceCatalogStore catalog, Clock clock, ZoneId zone, Duration hold) {
        this.catalog = catalog;
        this.clock = clock;
        this.zone = zone;
        this.hold = hold;
    }

    Clock clock() {
        return clock;
    }

    ZoneId zone() {
        return zone;
    }

    Duration hold() {
        return hold;
    }

    record Offered(ServiceProduct product, ServiceSetup setup, Location location) {
    }

    Offered offered(String slugOrId) {
        ServiceProduct product = catalog.publishedProduct(slugOrId).orElseThrow(StorefrontBookingSupport::notFound);
        ServiceSetup setup = catalog.setup(product.productId()).filter(ServiceSetup::active).orElseThrow(StorefrontBookingSupport::notFound);
        Location location = catalog.location(setup.storeId()).orElseThrow(StorefrontBookingSupport::notFound);
        return new Offered(product, setup, location);
    }

    static SlotDto slot(Slot s) {
        return new SlotDto(s.start(), s.end(), HOUR.format(s.time()), s.left());
    }

    static LocationDto location(Location l) {
        return new LocationDto(l.name(), l.address(), l.city());
    }

    static NotFoundException notFound() {
        return new NotFoundException("Este servicio no se puede reservar en línea.");
    }

    static String clip(String value, int max) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String s = value.strip().replaceAll("\\s+", " ");
        return s.length() <= max ? s : s.substring(0, max);
    }
}
