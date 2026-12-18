package com.essenza.draco.modules.bookings.application.input.storefront;

import java.util.List;

import com.essenza.draco.modules.bookings.application.dto.BookingDtos.OrderBookingDto;

/** Citas del pedido (enlace privado). */
public interface FindOrderBookingsUseCase {

    List<OrderBookingDto> ofOrder(String token, String clientKey);
}
