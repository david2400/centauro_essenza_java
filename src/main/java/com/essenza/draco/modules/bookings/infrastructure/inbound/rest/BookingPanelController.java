package com.essenza.draco.modules.bookings.infrastructure.inbound.rest;

import java.time.Instant;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.essenza.draco.modules.bookings.application.dto.BookingDtos.AgendaItemDto;
import com.essenza.draco.modules.bookings.application.dto.BookingDtos.RescheduleRequest;
import com.essenza.draco.modules.bookings.application.dto.BookingDtos.SaveSetupRequest;
import com.essenza.draco.modules.bookings.application.dto.BookingDtos.SetupDto;
import com.essenza.draco.modules.bookings.application.dto.BookingDtos.StatusRequest;
import com.essenza.draco.modules.bookings.application.services.BookingPanelService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/** Servicios con agenda en el panel (VENTAS.VER para leer, VENTAS.GESTIONAR para cambiar). */
@RestController
@RequestMapping("/bookings")
@Tag(name = "Bookings", description = "Servicios con agenda y citas")
public class BookingPanelController {

    private final BookingPanelService panel;

    public BookingPanelController(BookingPanelService panel) {
        this.panel = panel;
    }

    @Operation(summary = "Service setup", description = "Agenda del servicio (si no está configurado, valores sugeridos).")
    @GetMapping("/services/{productId}")
    public SetupDto setup(@PathVariable long productId) {
        return panel.setup(productId);
    }

    @Operation(summary = "Save service setup", description = "Convierte el producto en servicio con agenda o la cambia.")
    @PutMapping("/services/{productId}")
    public SetupDto save(@PathVariable long productId, @RequestBody SaveSetupRequest request) {
        return panel.saveSetup(productId, request);
    }

    @Operation(summary = "Agenda", description = "Citas entre dos fechas (máximo 62 días), opcionalmente de un servicio.")
    @GetMapping("/agenda")
    public List<AgendaItemDto> agenda(@RequestParam Instant from, @RequestParam Instant to, @RequestParam(required = false) Long productId) {
        return panel.agenda(from, to, productId);
    }

    @Operation(summary = "Booking status", description = "ATTENDED, NO_SHOW o CANCELLED (cancelar la cita no reembolsa: eso va por la orden).")
    @PostMapping("/{id}/status")
    public ResponseEntity<Void> status(@PathVariable long id, @RequestBody StatusRequest request) {
        panel.changeStatus(id, request == null ? null : request.status());
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Reschedule", description = "Mueve la cita si hay cupo y avisa al comprador.")
    @PostMapping("/{id}/reschedule")
    public ResponseEntity<Void> reschedule(@PathVariable long id, @RequestBody RescheduleRequest request) {
        panel.reschedule(id, request == null ? null : request.startsAt());
        return ResponseEntity.noContent().build();
    }
}
