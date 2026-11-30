package com.essenza.draco.modules.bookings.domain.model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.SortedSet;
import java.util.TreeSet;

/**
 * Agenda de un servicio: cuánto dura cada cita, el descanso entre citas, cuántas se atienden a la vez (personas o
 * cabinas), con cuánta anticipación se reserva, hasta cuántos días adelante, la sede y las franjas de cada día de la
 * semana. Los días bloqueados (festivos, vacaciones) no se ofrecen.
 */
public record ServiceSetup(int durationMinutes, int bufferMinutes, int capacity, int leadMinutes, int horizonDays, long storeId,
                           boolean active, List<Window> weekly, SortedSet<LocalDate> blackouts) {

    public static final int MAX_WINDOWS = 21;
    public static final int MAX_BLACKOUTS = 366;

    /** Franja de atención de un día de la semana, p. ej. lunes 09:00–12:00 (dentro del mismo día). */
    public record Window(DayOfWeek day, LocalTime start, LocalTime end) {

        public int startMinute() {
            return start.toSecondOfDay() / 60;
        }

        public int endMinute() {
            return end.toSecondOfDay() / 60;
        }
    }

    public ServiceSetup {
        weekly = List.copyOf(weekly);
        blackouts = new TreeSet<>(blackouts);
    }

    /** Valida y ordena la agenda. */
    public static ServiceSetup of(int durationMinutes, int bufferMinutes, int capacity, int leadMinutes, int horizonDays, Long storeId,
                                  boolean active, List<Window> weekly, List<LocalDate> blackouts) {
        BookingRuleViolation.check(durationMinutes >= 5 && durationMinutes <= 720, "La duración va de 5 minutos a 12 horas.");
        BookingRuleViolation.check(bufferMinutes >= 0 && bufferMinutes <= 240, "El descanso entre citas va de 0 a 240 minutos.");
        BookingRuleViolation.check(capacity >= 1 && capacity <= 50, "Las citas a la vez van de 1 a 50.");
        BookingRuleViolation.check(leadMinutes >= 0 && leadMinutes <= 30 * 24 * 60, "La anticipación va de 0 minutos a 30 días.");
        BookingRuleViolation.check(horizonDays >= 1 && horizonDays <= 180, "Se puede reservar de 1 a 180 días adelante.");
        BookingRuleViolation.check(storeId != null, "Elige la sede donde se presta el servicio.");
        List<Window> windows = new ArrayList<>(weekly == null ? List.of() : weekly);
        BookingRuleViolation.check(windows.size() <= MAX_WINDOWS, "Puedes tener hasta " + MAX_WINDOWS + " franjas por semana.");
        BookingRuleViolation.check(!active || !windows.isEmpty(), "Agrega al menos una franja de atención para activar el servicio.");
        for (Window w : windows) {
            BookingRuleViolation.check(w != null && w.day() != null && w.start() != null && w.end() != null, "Completa cada franja.");
            BookingRuleViolation.check(w.endMinute() > w.startMinute(), "Cada franja debe terminar después de empezar.");
            BookingRuleViolation.check(w.startMinute() + durationMinutes <= w.endMinute(),
                    "La franja del " + w.day() + " desde las " + w.start() + " no alcanza para una cita.");
        }
        windows.sort(Comparator.comparing(Window::day).thenComparing(Window::start));
        for (int i = 1; i < windows.size(); i++) {
            Window prev = windows.get(i - 1);
            Window cur = windows.get(i);
            BookingRuleViolation.check(prev.day() != cur.day() || cur.startMinute() >= prev.endMinute(),
                    "Las franjas del mismo día no se pueden cruzar.");
        }
        List<LocalDate> days = blackouts == null ? List.of() : blackouts;
        BookingRuleViolation.check(days.size() <= MAX_BLACKOUTS, "Puedes bloquear hasta " + MAX_BLACKOUTS + " días.");
        BookingRuleViolation.check(days.stream().allMatch(d -> d != null), "Revisa los días bloqueados.");
        return new ServiceSetup(durationMinutes, bufferMinutes, capacity, leadMinutes, horizonDays, storeId, active, windows,
                new TreeSet<>(days));
    }
}
