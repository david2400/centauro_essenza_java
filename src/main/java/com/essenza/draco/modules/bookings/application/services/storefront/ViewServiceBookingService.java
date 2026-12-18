package com.essenza.draco.modules.bookings.application.services.storefront;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.bookings.application.dto.BookingDtos.ServiceViewDto;
import com.essenza.draco.modules.bookings.application.input.storefront.ViewServiceBookingUseCase;
import com.essenza.draco.modules.bookings.application.services.storefront.StorefrontBookingSupport.Offered;
import com.essenza.draco.shared.common.sales.StorefrontCheckout;

/** Ficha de reserva del servicio: duración, sede y hasta cuándo se reserva. */
@Service
@Transactional(readOnly = true)
public class ViewServiceBookingService implements ViewServiceBookingUseCase {

    private final StorefrontCheckout store;
    private final StorefrontBookingSupport support;

    public ViewServiceBookingService(StorefrontCheckout store, StorefrontBookingSupport support) {
        this.store = store;
        this.support = support;
    }

    @Override
    public ServiceViewDto service(String slugOrId) {
        store.storeCompany();
        Offered offered = support.offered(slugOrId);
        return new ServiceViewDto(offered.product().productId(), offered.product().name(), offered.product().slug(),
                offered.product().price(), offered.setup().durationMinutes(), StorefrontBookingSupport.location(offered.location()),
                offered.setup().leadMinutes(), offered.setup().horizonDays(), support.zone().getId());
    }
}
