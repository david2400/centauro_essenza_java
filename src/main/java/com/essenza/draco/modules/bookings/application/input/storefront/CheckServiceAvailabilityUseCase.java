package com.essenza.draco.modules.bookings.application.input.storefront;

import java.time.LocalDate;

import com.essenza.draco.modules.bookings.application.dto.BookingDtos.AvailabilityDto;

/** Horarios libres del servicio desde la fecha. */
public interface CheckServiceAvailabilityUseCase {

    AvailabilityDto availability(String slugOrId, LocalDate from, Integer days);
}
