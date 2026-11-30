package com.essenza.draco.modules.bookings.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.essenza.draco.modules.bookings.domain.model.BookingRuleViolation;
import com.essenza.draco.modules.bookings.domain.model.BookingStatus;
import com.essenza.draco.modules.bookings.domain.model.ServiceSetup;
import com.essenza.draco.modules.bookings.domain.model.SlotPlanner;
import com.essenza.draco.modules.bookings.domain.model.SlotPlanner.Taken;

class SlotPlannerTest {

    static final ZoneId BOGOTA = ZoneId.of("America/Bogota");
    /** Lunes 30 de noviembre de 2026, 08:00 en Bogotá. */
    static final Instant MONDAY_8AM = Instant.parse("2026-11-30T13:00:00Z");

    static ServiceSetup setup(int capacity, int lead, List<LocalDate> blackouts) {
        return ServiceSetup.of(60, 15, capacity, lead, 30, 3L, true,
                List.of(new ServiceSetup.Window(DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(12, 0)),
                        new ServiceSetup.Window(DayOfWeek.TUESDAY, LocalTime.of(14, 0), LocalTime.of(16, 0))), blackouts);
    }

    @Test
    void offersSlotsInsideTheWindowsWithBufferAndLeadTime() {
        var days = SlotPlanner.plan(setup(1, 120, List.of()), LocalDate.of(2026, 11, 30), 2, MONDAY_8AM, BOGOTA, List.of());
        assertThat(days).hasSize(2);
        // 9:00 queda antes de las 2 h de anticipación; 10:15 sí (60 min + 15 de descanso). 11:30 ya no cabe antes de las 12.
        assertThat(days.get(0).slots()).extracting(s -> s.time().toString()).containsExactly("10:15");
        assertThat(days.get(1).slots()).extracting(s -> s.time().toString()).containsExactly("14:00");
    }

    @Test
    void takenBookingsUseCapacityByOverlapAndBlackoutsCloseTheDay() {
        Instant tuesday2pm = Instant.parse("2026-12-01T19:00:00Z");
        var taken = List.of(new Taken(tuesday2pm.plusSeconds(30 * 60), tuesday2pm.plusSeconds(90 * 60)));
        assertThat(SlotPlanner.find(setup(1, 0, List.of()), tuesday2pm, MONDAY_8AM, BOGOTA, taken)).isEmpty();
        assertThat(SlotPlanner.find(setup(2, 0, List.of()), tuesday2pm, MONDAY_8AM, BOGOTA, taken))
                .hasValueSatisfying(s -> assertThat(s.left()).isEqualTo(1));
        assertThat(SlotPlanner.find(setup(2, 0, List.of(LocalDate.of(2026, 12, 1))), tuesday2pm, MONDAY_8AM, BOGOTA, taken)).isEmpty();
        assertThat(SlotPlanner.find(setup(2, 0, List.of()), tuesday2pm.plusSeconds(60), MONDAY_8AM, BOGOTA, taken)).isEmpty();
    }

    @Test
    void validatesTheSetup() {
        assertThatThrownBy(() -> ServiceSetup.of(60, 0, 1, 0, 30, 3L, true, List.of(), List.of()))
                .isInstanceOf(BookingRuleViolation.class);
        assertThatThrownBy(() -> ServiceSetup.of(60, 0, 1, 0, 30, 3L, true,
                List.of(new ServiceSetup.Window(DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(12, 0)),
                        new ServiceSetup.Window(DayOfWeek.MONDAY, LocalTime.of(11, 0), LocalTime.of(13, 0))), List.of()))
                .hasMessageContaining("cruzar");
        assertThatThrownBy(() -> ServiceSetup.of(90, 0, 1, 0, 30, 3L, false,
                List.of(new ServiceSetup.Window(DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(10, 0))), List.of()))
                .hasMessageContaining("no alcanza");
    }

    @Test
    void lateWindowsNeverWrapPastMidnight() {
        ServiceSetup late = ServiceSetup.of(60, 0, 1, 0, 30, 3L, true,
                List.of(new ServiceSetup.Window(DayOfWeek.MONDAY, LocalTime.of(22, 0), LocalTime.of(23, 59))), List.of());
        var days = SlotPlanner.plan(late, LocalDate.of(2026, 11, 30), 1, MONDAY_8AM, BOGOTA, List.of());
        assertThat(days).singleElement().satisfies(d -> assertThat(d.slots()).extracting(s -> s.time().toString()).containsExactly("22:00"));
    }

    @Test
    void statusTransitions() {
        assertThat(BookingStatus.CONFIRMED.canMoveTo(BookingStatus.ATTENDED)).isTrue();
        assertThat(BookingStatus.PENDING_PAYMENT.canMoveTo(BookingStatus.ATTENDED)).isFalse();
        assertThat(BookingStatus.CANCELLED.canMoveTo(BookingStatus.CONFIRMED)).isFalse();
        assertThat(BookingStatus.ATTENDED.canMoveTo(BookingStatus.NO_SHOW)).isTrue();
        assertThat(BookingStatus.NO_SHOW.reschedulable()).isFalse();
    }
}
