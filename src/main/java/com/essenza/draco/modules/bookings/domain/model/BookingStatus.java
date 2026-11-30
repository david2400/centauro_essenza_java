package com.essenza.draco.modules.bookings.domain.model;

import java.util.Locale;
import java.util.Set;

/**
 * Estado de una cita. Se crea esperando el pago (separa el horario por un tiempo), queda confirmada al pagarse, y el
 * panel la marca atendida, no asistió o cancelada.
 */
public enum BookingStatus {
    PENDING_PAYMENT, CONFIRMED, ATTENDED, NO_SHOW, CANCELLED;

    /** Lo que el panel puede marcar a mano. */
    public static final Set<BookingStatus> PANEL_TARGETS = Set.of(ATTENDED, NO_SHOW, CANCELLED);

    public static BookingStatus parse(String value) {
        try {
            return valueOf(value == null ? "" : value.strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new BookingRuleViolation("Estado de cita no válido: " + value + ".");
        }
    }

    /** ¿Ocupa el horario? (las que esperan pago, solo mientras dura la separación: lo decide quien consulta). */
    public boolean holdsSlot() {
        return this != CANCELLED;
    }

    /** ¿Se puede pasar a {@code target} desde el panel? Atendida y no asistió se pueden corregir entre sí. */
    public boolean canMoveTo(BookingStatus target) {
        if (!PANEL_TARGETS.contains(target) || target == this) {
            return false;
        }
        return switch (this) {
            case PENDING_PAYMENT -> target == CANCELLED;
            case CONFIRMED -> true;
            case ATTENDED -> target == NO_SHOW;
            case NO_SHOW -> target == ATTENDED;
            case CANCELLED -> false;
        };
    }

    /** ¿Se puede mover de horario? */
    public boolean reschedulable() {
        return this == PENDING_PAYMENT || this == CONFIRMED;
    }
}
