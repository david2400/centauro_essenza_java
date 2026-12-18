package com.essenza.draco.modules.marketplace.application.input.offer;

import com.essenza.draco.modules.marketplace.application.dto.OfferDtos.OfferDetailDto;
import com.essenza.draco.modules.marketplace.application.dto.OfferDtos.SaveOfferRequest;

/** Edita las condiciones de la oferta con control de versión. */
public interface UpdateOfferUseCase {

    OfferDetailDto update(long id, SaveOfferRequest request);
}
