package com.essenza.draco.modules.bookings.application.services.storefront;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.bookings.domain.dto.BookingDtos.AvailabilityDto;
import com.essenza.draco.modules.bookings.domain.dto.BookingDtos.DayDto;
import com.essenza.draco.modules.bookings.application.input.storefront.CheckServiceAvailabilityUseCase;
import com.essenza.draco.modules.bookings.application.output.repository.BookingStore;
import com.essenza.draco.modules.bookings.application.services.storefront.StorefrontBookingSupport.Offered;
import com.essenza.draco.modules.bookings.domain.model.SlotPlanner;
import com.essenza.draco.shared.common.sales.StorefrontCheckout;

/** Horarios libres del servicio desde la fecha. */
@Service
@Transactional(readOnly = true)
public class CheckServiceAvailabilityService implements CheckServiceAvailabilityUseCase {

    private final StorefrontCheckout store;
    private final BookingStore bookings;
    private final StorefrontBookingSupport support;

    public CheckServiceAvailabilityService(StorefrontCheckout store, BookingStore bookings, StorefrontBookingSupport support) {
        this.store = store;
        this.bookings = bookings;
        this.support = support;
    }

    @Override
    public AvailabilityDto availability(String slugOrId, LocalDate from, Integer days) {
        store.storeCompany();
        Offered offered = support.offered(slugOrId);
        Instant now = support.clock().instant();
        int span = days == null ? 7 : Math.max(1, Math.min(days, SlotPlanner.MAX_DAYS));
        LocalDate first = from == null ? LocalDate.ofInstant(now, support.zone()) : from;
        Instant windowStart = first.atStartOfDay(support.zone()).toInstant();
        Instant windowEnd = first.plusDays(span + 1L).atStartOfDay(support.zone()).toInstant();
        var taken = bookings.taken(offered.product().productId(), windowStart, windowEnd, now.minus(support.hold()), null);
        List<DayDto> out = SlotPlanner.plan(offered.setup(), first, span, now, support.zone(), taken).stream()
                .map(d -> new DayDto(d.date(), d.slots().stream().map(StorefrontBookingSupport::slot).toList())).toList();
        return new AvailabilityDto(support.zone().getId(), out);
    }
}
