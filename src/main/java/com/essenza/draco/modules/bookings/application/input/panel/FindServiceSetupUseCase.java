package com.essenza.draco.modules.bookings.application.input.panel;

import com.essenza.draco.modules.bookings.application.dto.BookingDtos.SetupDto;

/** Agenda del servicio (si no está configurada, valores sugeridos). */
public interface FindServiceSetupUseCase {

    SetupDto setup(long productId);
}
