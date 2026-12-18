package com.essenza.draco.modules.bookings.application.input.storefront;

import com.essenza.draco.modules.bookings.application.dto.BookingDtos.BookRequest;
import com.essenza.draco.modules.bookings.application.dto.BookingDtos.BookingCheckoutDto;

/** Separa el horario y abre la compra; 409 si alguien lo tomó primero. */
public interface BookAppointmentUseCase {

    BookingCheckoutDto book(String slugOrId, BookRequest request, String clientKey);
}
