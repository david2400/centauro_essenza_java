package com.essenza.draco.modules.bookings.application.services.storefront;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.bookings.domain.dto.BookingDtos.LocationDto;
import com.essenza.draco.modules.bookings.domain.dto.BookingDtos.OrderBookingDto;
import com.essenza.draco.modules.bookings.application.input.storefront.FindOrderBookingsUseCase;
import com.essenza.draco.modules.bookings.application.output.repository.BookingStore;
import com.essenza.draco.shared.common.sales.StorefrontCheckout;

/** Citas del pedido (enlace privado). */
@Service
@Transactional(readOnly = true)
public class FindOrderBookingsService implements FindOrderBookingsUseCase {

    private final StorefrontCheckout store;
    private final BookingStore bookings;

    public FindOrderBookingsService(StorefrontCheckout store, BookingStore bookings) {
        this.store = store;
        this.bookings = bookings;
    }

    @Override
    public List<OrderBookingDto> ofOrder(String token, String clientKey) {
        long purchase = store.purchaseFor(token, clientKey);
        return bookings.byPurchase(purchase).stream().map(b -> new OrderBookingDto(b.id(), b.productName(), b.start(), b.end(),
                b.status(), b.storeName() == null ? null : new LocationDto(b.storeName(), b.storeAddress(), b.storeCity()))).toList();
    }
}
