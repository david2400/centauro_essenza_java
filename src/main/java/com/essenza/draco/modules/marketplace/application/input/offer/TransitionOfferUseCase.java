package com.essenza.draco.modules.marketplace.application.input.offer;

import com.essenza.draco.modules.marketplace.application.dto.OfferDtos.OfferDetailDto;
import com.essenza.draco.modules.marketplace.application.dto.OfferDtos.OfferTransitionRequest;

/** Cambia el estado de la oferta según el flujo de moderación. */
public interface TransitionOfferUseCase {

    OfferDetailDto transition(long id, OfferTransitionRequest request);
}
