package com.essenza.draco.modules.bookings.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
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
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.essenza.draco.modules.bookings.domain.dto.BookingDtos.SaveSetupRequest;
import com.essenza.draco.modules.bookings.domain.dto.BookingDtos.WindowDto;
import com.essenza.draco.modules.bookings.application.output.repository.BookingStore;
import com.essenza.draco.modules.bookings.application.output.repository.BookingStore.BookingRow;
import com.essenza.draco.modules.bookings.application.output.repository.ServiceCatalogStore;
import com.essenza.draco.modules.bookings.application.output.repository.ServiceCatalogStore.Location;
import com.essenza.draco.modules.bookings.application.output.repository.ServiceCatalogStore.ServiceProduct;
import com.essenza.draco.modules.bookings.application.services.panel.BookingPanelSupport;
import com.essenza.draco.modules.bookings.application.services.panel.ChangeBookingStatusService;
import com.essenza.draco.modules.bookings.application.services.panel.RescheduleBookingService;
import com.essenza.draco.modules.bookings.application.services.panel.SaveServiceSetupService;
import com.essenza.draco.modules.bookings.domain.model.ServiceSetup;
import com.essenza.draco.modules.bookings.domain.model.SlotPlanner.Taken;
import com.essenza.draco.shared.common.sales.BookingNotices;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

class BookingPanelServiceTest {

    static final Instant NOW = Instant.parse("2026-11-30T13:00:00Z");
    static final Instant START = Instant.parse("2026-12-01T15:00:00Z");

    ServiceCatalogStore catalog = mock(ServiceCatalogStore.class);
    BookingStore bookings = mock(BookingStore.class);
    BookingNotices hooks = mock(BookingNotices.class);
    ActorProvider actors = mock(ActorProvider.class);
    BookingPanelSupport support = new BookingPanelSupport(catalog, actors, Clock.fixed(NOW, ZoneOffset.UTC), Duration.ofMinutes(30));
    SaveServiceSetupService saveSetupService = new SaveServiceSetupService(catalog, support);
    RescheduleBookingService rescheduleService = new RescheduleBookingService(catalog, bookings, hooks, support);
    ChangeBookingStatusService changeStatusService = new ChangeBookingStatusService(bookings, support);

    @BeforeEach
    void setUp() {
        when(actors.current()).thenReturn(new RequestActor(7, "u1", "Ana", Set.of("VENTAS.GESTIONAR")));
        when(catalog.product(5)).thenReturn(Optional.of(new ServiceProduct(5, 50L, "Masaje", "masaje", BigDecimal.TEN, null)));
        when(catalog.location(3)).thenReturn(Optional.of(new Location(3, "Sede", "Calle 1", "Medellín")));
        when(catalog.lockSetup(5)).thenReturn(Optional.of(ServiceSetup.of(60, 0, 1, 0, 30, 3L, true,
                List.of(new ServiceSetup.Window(DayOfWeek.TUESDAY, LocalTime.of(9, 0), LocalTime.of(12, 0))), List.of())));
    }

    BookingRow row(String status) {
        return new BookingRow(9, 5, "Masaje", 90, "ORD-1", "PAID", "CMP-1", 3L, "Sede", "Calle 1", "Medellín", START,
                START.plusSeconds(3600), status, "Luis", null, NOW.minusSeconds(3600));
    }

    @Test
    void savesAValidSetup() {
        var dto = saveSetupService.saveSetup(5, new SaveSetupRequest(true, 45, 15, 2, 60, 30, 3L, List.of(new WindowDto(1, "09:00", "12:00")), List.of()));
        assertThat(dto.configured()).isTrue();
        assertThat(dto.weekly()).singleElement().satisfies(w -> assertThat(w.start()).isEqualTo("09:00"));
        verify(catalog).saveSetup(eq(5L), any(), eq("Ana"), eq(NOW));
    }

    @Test
    void reschedulesWhenThereIsRoomAndTellsTheBuyer() {
        when(bookings.lock(7, 9)).thenReturn(Optional.of(row("CONFIRMED")));
        Instant next = START.plusSeconds(7200);
        when(bookings.taken(eq(5L), eq(next), any(), any(), eq(9L))).thenReturn(List.of());
        rescheduleService.reschedule(9, next);
        verify(bookings).reschedule(9, next, next.plusSeconds(3600), "Ana", NOW);
        verify(hooks).bookingRescheduled(90, 9, next);

        when(bookings.taken(eq(5L), eq(next), any(), any(), eq(9L))).thenReturn(List.of(new Taken(next, next.plusSeconds(3600))));
        assertThatThrownBy(() -> rescheduleService.reschedule(9, next)).isInstanceOf(ConflictException.class);
    }

    @Test
    void cannotMarkAttendanceBeforeTheAppointment() {
        when(bookings.lock(7, 9)).thenReturn(Optional.of(row("CONFIRMED")));
        assertThatThrownBy(() -> changeStatusService.changeStatus(9, "ATTENDED")).hasMessageContaining("aún no");
        changeStatusService.changeStatus(9, "CANCELLED");
        verify(bookings).setStatus(9, "CANCELLED", "Ana", NOW);
        when(bookings.lock(7, 9)).thenReturn(Optional.of(row("CANCELLED")));
        assertThatThrownBy(() -> changeStatusService.changeStatus(9, "NO_SHOW")).isInstanceOf(ConflictException.class);
        verify(hooks, never()).bookingRescheduled(anyLong(), anyLong(), any());
    }
}
