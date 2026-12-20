package com.essenza.draco.modules.bookings.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.essenza.draco.modules.bookings.domain.dto.BookingDtos.BookRequest;
import com.essenza.draco.modules.bookings.application.output.repository.BookingStore;
import com.essenza.draco.modules.bookings.application.output.repository.BookingStore.NewBooking;
import com.essenza.draco.modules.bookings.application.output.repository.ServiceCatalogStore;
import com.essenza.draco.modules.bookings.application.output.repository.ServiceCatalogStore.Location;
import com.essenza.draco.modules.bookings.application.output.repository.ServiceCatalogStore.ServiceProduct;
import com.essenza.draco.modules.bookings.application.services.storefront.BookAppointmentService;
import com.essenza.draco.modules.bookings.application.services.storefront.CheckServiceAvailabilityService;
import com.essenza.draco.modules.bookings.application.services.storefront.StorefrontBookingSupport;
import com.essenza.draco.modules.bookings.domain.model.ServiceSetup;
import com.essenza.draco.modules.bookings.domain.model.SlotPlanner.Taken;
import com.essenza.draco.modules.bookings.domain.dto.BookingDtos.BuyerDto;
import com.essenza.draco.shared.common.sales.StorefrontCheckout;
import com.essenza.draco.shared.common.sales.StorefrontCheckout.Placed;
import com.essenza.draco.shared.exceptions.ConflictException;

class StorefrontBookingServiceTest {

    static final ZoneId BOGOTA = ZoneId.of("America/Bogota");
    static final Instant NOW = Instant.parse("2026-11-30T13:00:00Z"); // lunes 8:00
    static final Instant MONDAY_10 = Instant.parse("2026-11-30T15:00:00Z");

    StorefrontCheckout store = mock(StorefrontCheckout.class);
    ServiceCatalogStore catalog = mock(ServiceCatalogStore.class);
    BookingStore bookings = mock(BookingStore.class);
    StorefrontBookingSupport support = new StorefrontBookingSupport(catalog, Clock.fixed(NOW, ZoneOffset.UTC), BOGOTA,
            Duration.ofMinutes(30));
    CheckServiceAvailabilityService availabilityService = new CheckServiceAvailabilityService(store, bookings, support);
    BookAppointmentService bookService = new BookAppointmentService(store, catalog, bookings, support);
    ServiceSetup setup = ServiceSetup.of(60, 0, 1, 60, 30, 3L, true,
            List.of(new ServiceSetup.Window(DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(12, 0))), List.of());

    @BeforeEach
    void setUp() {
        when(store.storeCompany()).thenReturn(7L);
        when(catalog.publishedProduct("masaje")).thenReturn(Optional.of(new ServiceProduct(5, 50L, "Masaje", "masaje", BigDecimal.TEN, null)));
        when(catalog.setup(5)).thenReturn(Optional.of(setup));
        when(catalog.lockSetup(5)).thenReturn(Optional.of(setup));
        when(catalog.location(3)).thenReturn(Optional.of(new Location(3, "Sede Centro", "Calle 1", "Medellín")));
    }

    @Test
    void showsFreeSlotsInLocalTime() {
        when(bookings.taken(eq(5L), any(), any(), eq(NOW.minus(Duration.ofMinutes(30))), isNull()))
                .thenReturn(List.of(new Taken(MONDAY_10, MONDAY_10.plusSeconds(3600))));
        var days = availabilityService.availability("masaje", null, 1).days();
        assertThat(days).singleElement().satisfies(d -> assertThat(d.slots()).extracting(s -> s.time()).containsExactly("09:00", "11:00"));
    }

    @Test
    void booksAFreeSlotAndPaysLikeAnyPurchase() {
        when(store.pickupOrder(any(), eq("1.1.1.1"))).thenReturn(new Placed("tok", "CMP-1", BigDecimal.TEN, "https://pago", 40, 90, "Ana"));
        var request = new BookRequest(MONDAY_10, new BuyerDto("Ana", "CC", "1", "ana@correo.co", "300"), 1L, true, "Primera vez");
        var result = bookService.book("masaje", request, "1.1.1.1");
        assertThat(result.token()).isEqualTo("tok");
        assertThat(result.checkoutUrl()).isEqualTo("https://pago");
        ArgumentCaptor<StorefrontCheckout.PickupOrder> order = ArgumentCaptor.forClass(StorefrontCheckout.PickupOrder.class);
        verify(store).pickupOrder(order.capture(), eq("1.1.1.1"));
        assertThat(order.getValue().storeId()).isEqualTo(3);
        assertThat(order.getValue().deliveryNote()).isEqualTo("Cita: 2026-11-30 10:00 · Primera vez");
        ArgumentCaptor<NewBooking> saved = ArgumentCaptor.forClass(NewBooking.class);
        verify(bookings).insert(saved.capture());
        assertThat(saved.getValue().orderId()).isEqualTo(90L);
        assertThat(saved.getValue().end()).isEqualTo(MONDAY_10.plusSeconds(3600));
    }

    @Test
    void aTakenOrMisalignedSlotIsRejected() {
        when(bookings.taken(anyLong(), any(), any(), any(), isNull())).thenReturn(List.of(new Taken(MONDAY_10, MONDAY_10.plusSeconds(3600))));
        var request = new BookRequest(MONDAY_10, new BuyerDto("Ana", "CC", "1", "ana@correo.co", "300"), 1L, true, null);
        assertThatThrownBy(() -> bookService.book("masaje", request, "1.1.1.1")).isInstanceOf(ConflictException.class);
        when(bookings.taken(anyLong(), any(), any(), any(), isNull())).thenReturn(List.of());
        var misaligned = new BookRequest(MONDAY_10.plusSeconds(600), request.buyer(), 1L, true, null);
        assertThatThrownBy(() -> bookService.book("masaje", misaligned, "1.1.1.1")).isInstanceOf(ConflictException.class);
        verify(store, never()).pickupOrder(any(), any());
    }
}
