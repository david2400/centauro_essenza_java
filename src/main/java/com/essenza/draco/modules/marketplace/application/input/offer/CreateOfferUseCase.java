package com.essenza.draco.modules.marketplace.application.input.offer;

import com.essenza.draco.modules.marketplace.domain.dto.OfferDtos.OfferDetailDto;
import com.essenza.draco.modules.marketplace.domain.dto.OfferDtos.SaveOfferRequest;

/** Crea una oferta de vendedor externo en borrador sobre un SKU del catálogo. */
public interface CreateOfferUseCase {

    OfferDetailDto create(SaveOfferRequest request);
}
