package com.essenza.draco.modules.bookings.application.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/** Servicios con agenda: lo que ve la tienda y lo que maneja el panel (JSON en snake_case). */
public final class BookingDtos {

    private BookingDtos() {
    }

    // ── Tienda ────────────────────────────────────────────────────────────

    public record LocationDto(String name, String address, String city) {
    }

    /** Ficha de reserva de un servicio. {@code zone}: zona horaria de los horarios. */
    public record ServiceViewDto(long productId, String name, String slug, BigDecimal price, int durationMinutes, LocationDto location,
                                 int leadMinutes, int horizonDays, String zone) {
    }

    /** {@code time}: hora local de la sede (HH:mm). */
    public record SlotDto(Instant startsAt, Instant endsAt, String time, int left) {
    }

    public record DayDto(LocalDate date, List<SlotDto> slots) {
    }

    public record AvailabilityDto(String zone, List<DayDto> days) {
    }

    /** Quien toma el servicio (las mismas reglas que el comprador del carrito). */
    public record BuyerDto(String name, String docType, String docNumber, String email, String phone) {
    }

    /** Reservar y pagar: el horario elegido, quién toma el servicio y el medio de pago. */
    public record BookRequest(Instant startsAt, BuyerDto buyer, Long paymentMethodId, Boolean acceptTerms, String notes) {
    }

    /** Igual que el checkout del carrito: enlace privado del pedido y link de pago. */
    public record BookingCheckoutDto(String token, String purchaseNumber, BigDecimal total, String checkoutUrl) {
    }

    /** Cita de un pedido, para el comprador. */
    public record OrderBookingDto(long id, String productName, Instant startsAt, Instant endsAt, String status, LocationDto location) {
    }

    // ── Panel ─────────────────────────────────────────────────────────────

    /** {@code day}: 1 = lunes … 7 = domingo; horas HH:mm. */
    public record WindowDto(int day, String start, String end) {
    }

    public record SetupDto(long productId, String productName, boolean configured, boolean active, int durationMinutes, int bufferMinutes,
                           int capacity, int leadMinutes, int horizonDays, Long storeId, List<WindowDto> weekly, List<LocalDate> blackouts) {
    }

    public record SaveSetupRequest(Boolean active, Integer durationMinutes, Integer bufferMinutes, Integer capacity, Integer leadMinutes,
                                   Integer horizonDays, Long storeId, List<WindowDto> weekly, List<LocalDate> blackouts) {
    }

    /** {@code overbooked}: hay más citas cruzadas que cupo (p. ej. se pagó tarde o se movió a mano). */
    public record AgendaItemDto(long id, long productId, String productName, Instant startsAt, Instant endsAt, String status,
                                String customerName, String notes, String orderNumber, String purchaseNumber, String orderState,
                                String storeName, boolean overbooked) {
    }

    public record StatusRequest(String status) {
    }

    public record RescheduleRequest(Instant startsAt) {
    }
}
