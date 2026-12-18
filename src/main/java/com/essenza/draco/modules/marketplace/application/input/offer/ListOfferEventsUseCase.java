package com.essenza.draco.modules.marketplace.application.input.offer;

import java.util.List;

import com.essenza.draco.modules.marketplace.application.dto.OfferDtos.OfferEventDto;

/** Auditoría de la oferta: actor, fecha, acción, estados y motivo. */
public interface ListOfferEventsUseCase {

    List<OfferEventDto> events(long id);
}
