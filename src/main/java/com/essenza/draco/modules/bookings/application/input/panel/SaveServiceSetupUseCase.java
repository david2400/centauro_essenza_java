package com.essenza.draco.modules.bookings.application.input.panel;

import com.essenza.draco.modules.bookings.application.dto.BookingDtos.SaveSetupRequest;
import com.essenza.draco.modules.bookings.application.dto.BookingDtos.SetupDto;

/** Convierte el producto en servicio con agenda o la cambia. */
public interface SaveServiceSetupUseCase {

    SetupDto saveSetup(long productId, SaveSetupRequest request);
}
