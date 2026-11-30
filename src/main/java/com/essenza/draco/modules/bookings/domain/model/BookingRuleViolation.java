package com.essenza.draco.modules.bookings.domain.model;

/** Regla de reservas incumplida (400 con el mensaje para quien la ve). */
public class BookingRuleViolation extends IllegalArgumentException {

    public BookingRuleViolation(String message) {
        super(message);
    }

    public static void check(boolean condition, String message) {
        if (!condition) {
            throw new BookingRuleViolation(message);
        }
    }
}
