package com.essenza.draco.modules.bookings.domain.model;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Horarios que se ofrecen: dentro de las franjas del día, citas de la duración del servicio separadas por el descanso,
 * desde la anticipación mínima y hasta el horizonte; sin días bloqueados y con cupo según las citas que ya se cruzan con
 * cada horario (cuentan por cruce, no por hora exacta: un cambio de duración no permite sobrecupo).
 */
public final class SlotPlanner {

    public static final int MAX_DAYS = 14;

    /** Cita que ocupa cupo, de {@code start} a {@code end}. */
    public record Taken(Instant start, Instant end) {
    }

    public record Slot(Instant start, Instant end, LocalTime time, int left) {
    }

    public record Day(LocalDate date, List<Slot> slots) {
    }

    private SlotPlanner() {
    }

    /** Días desde {@code from} (máximo {@value #MAX_DAYS}), solo los que tienen horarios libres. */
    public static List<Day> plan(ServiceSetup setup, LocalDate from, int days, Instant now, ZoneId zone, List<Taken> taken) {
        if (!setup.active()) {
            return List.of();
        }
        LocalDate today = LocalDate.ofInstant(now, zone);
        LocalDate first = from == null || from.isBefore(today) ? today : from;
        LocalDate last = min(first.plusDays(Math.max(1, Math.min(days, MAX_DAYS)) - 1L), today.plusDays(setup.horizonDays() - 1L));
        Instant earliest = now.plus(setup.leadMinutes(), ChronoUnit.MINUTES);
        List<Day> out = new ArrayList<>();
        for (LocalDate date = first; !date.isAfter(last); date = date.plusDays(1)) {
            List<Slot> slots = slots(setup, date, zone, earliest, taken);
            if (!slots.isEmpty()) {
                out.add(new Day(date, slots));
            }
        }
        return out;
    }

    /** El horario que empieza en {@code start}, si se ofrece y tiene cupo. */
    public static Optional<Slot> find(ServiceSetup setup, Instant start, Instant now, ZoneId zone, List<Taken> taken) {
        if (!setup.active() || start == null) {
            return Optional.empty();
        }
        LocalDate date = LocalDate.ofInstant(start, zone);
        LocalDate today = LocalDate.ofInstant(now, zone);
        if (date.isBefore(today) || date.isAfter(today.plusDays(setup.horizonDays() - 1L))) {
            return Optional.empty();
        }
        return slots(setup, date, zone, now.plus(setup.leadMinutes(), ChronoUnit.MINUTES), taken).stream()
                .filter(s -> s.start().equals(start)).findFirst();
    }

    /** Citas a la vez que quedan entre {@code start} y {@code end}. */
    public static int left(int capacity, Instant start, Instant end, List<Taken> taken) {
        long busy = taken.stream().filter(t -> t.start().isBefore(end) && t.end().isAfter(start)).count();
        return (int) Math.max(0, capacity - busy);
    }

    private static List<Slot> slots(ServiceSetup setup, LocalDate date, ZoneId zone, Instant earliest, List<Taken> taken) {
        if (setup.blackouts().contains(date)) {
            return List.of();
        }
        List<Slot> out = new ArrayList<>();
        int duration = setup.durationMinutes();
        int step = duration + setup.bufferMinutes();
        for (ServiceSetup.Window w : setup.weekly()) {
            if (w.day() != date.getDayOfWeek()) {
                continue;
            }
            for (int minute = w.startMinute(); minute + duration <= w.endMinute(); minute += step) {
                LocalTime time = LocalTime.ofSecondOfDay(minute * 60L);
                Instant start = date.atTime(time).atZone(zone).toInstant();
                Instant end = start.plus(duration, ChronoUnit.MINUTES);
                if (!start.isBefore(earliest)) {
                    int left = left(setup.capacity(), start, end, taken);
                    if (left > 0) {
                        out.add(new Slot(start, end, time, left));
                    }
                }
            }
        }
        return out;
    }

    private static LocalDate min(LocalDate a, LocalDate b) {
        return a.isBefore(b) ? a : b;
    }
}
