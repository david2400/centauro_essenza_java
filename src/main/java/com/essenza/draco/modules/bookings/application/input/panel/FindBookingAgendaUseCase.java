package com.essenza.draco.modules.bookings.application.input.panel;

import java.time.Instant;
import java.util.List;

import com.essenza.draco.modules.bookings.application.dto.BookingDtos.AgendaItemDto;

/** Citas entre dos fechas (máximo 62 días), opcionalmente de un servicio. */
public interface FindBookingAgendaUseCase {

    List<AgendaItemDto> agenda(Instant from, Instant to, Long productId);
}
