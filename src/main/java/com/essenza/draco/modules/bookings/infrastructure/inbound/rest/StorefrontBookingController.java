package com.essenza.draco.modules.bookings.infrastructure.inbound.rest;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.essenza.draco.modules.bookings.application.dto.BookingDtos.AvailabilityDto;
import com.essenza.draco.modules.bookings.application.dto.BookingDtos.BookingCheckoutDto;
import com.essenza.draco.modules.bookings.application.dto.BookingDtos.BookRequest;
import com.essenza.draco.modules.bookings.application.dto.BookingDtos.OrderBookingDto;
import com.essenza.draco.modules.bookings.application.dto.BookingDtos.ServiceViewDto;
import com.essenza.draco.modules.bookings.application.input.storefront.BookAppointmentUseCase;
import com.essenza.draco.modules.bookings.application.input.storefront.CheckServiceAvailabilityUseCase;
import com.essenza.draco.modules.bookings.application.input.storefront.FindOrderBookingsUseCase;
import com.essenza.draco.modules.bookings.application.input.storefront.ViewServiceBookingUseCase;
import com.essenza.draco.shared.common.web.ClientKeys;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;

/** Reservar servicios desde la tienda en línea (público, como el resto de /storefront). */
@RestController
@Tag(name = "Storefront", description = "Tienda en línea")
public class StorefrontBookingController {

    private final ViewServiceBookingUseCase viewService;
    private final CheckServiceAvailabilityUseCase checkAvailability;
    private final BookAppointmentUseCase bookAppointment;
    private final FindOrderBookingsUseCase findOrderBookings;
    private final boolean trustForwarded;

    public StorefrontBookingController(ViewServiceBookingUseCase viewService, CheckServiceAvailabilityUseCase checkAvailability,
                                       BookAppointmentUseCase bookAppointment, FindOrderBookingsUseCase findOrderBookings,
                                       @Value("${essenza.storefront.trust-forwarded-for:false}") boolean trustForwarded) {
        this.viewService = viewService;
        this.checkAvailability = checkAvailability;
        this.bookAppointment = bookAppointment;
        this.findOrderBookings = findOrderBookings;
        this.trustForwarded = trustForwarded;
    }

    @Operation(summary = "Service", description = "Ficha de reserva: duración, sede y hasta cuándo se reserva. 404 si no es un servicio.")
    @GetMapping("/storefront/services/{slug}")
    public ResponseEntity<ServiceViewDto> service(@PathVariable String slug) {
        return ResponseEntity.ok().cacheControl(CacheControl.noCache()).body(viewService.service(slug));
    }

    @Operation(summary = "Slots", description = "Horarios libres desde la fecha (máximo 14 días).")
    @GetMapping("/storefront/services/{slug}/slots")
    public ResponseEntity<AvailabilityDto> slots(@PathVariable String slug,
                                                 @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                                 @RequestParam(required = false) Integer days) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(checkAvailability.availability(slug, from, days));
    }

    @Operation(summary = "Book", description = "Separa el horario y crea la compra con su link de pago.")
    @PostMapping("/storefront/services/{slug}/bookings")
    public ResponseEntity<BookingCheckoutDto> book(@PathVariable String slug, @RequestBody BookRequest request, HttpServletRequest http) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(bookAppointment.book(slug, request, ClientKeys.of(http, trustForwarded)));
    }

    @Operation(summary = "Order bookings", description = "Citas del pedido (enlace privado).")
    @GetMapping("/storefront/orders/{token}/bookings")
    public ResponseEntity<List<OrderBookingDto>> ofOrder(@PathVariable String token, HttpServletRequest http) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(findOrderBookings.ofOrder(token, ClientKeys.of(http, trustForwarded)));
    }
}
