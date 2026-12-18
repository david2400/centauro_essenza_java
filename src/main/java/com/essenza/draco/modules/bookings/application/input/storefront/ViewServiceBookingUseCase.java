package com.essenza.draco.modules.bookings.application.input.storefront;

import com.essenza.draco.modules.bookings.application.dto.BookingDtos.ServiceViewDto;

/** Ficha de reserva del servicio: duración, sede y hasta cuándo se reserva. */
public interface ViewServiceBookingUseCase {

    ServiceViewDto service(String slugOrId);
}
