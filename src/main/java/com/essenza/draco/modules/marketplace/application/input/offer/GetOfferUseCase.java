package com.essenza.draco.modules.marketplace.application.input.offer;

import com.essenza.draco.modules.marketplace.application.dto.OfferDtos.OfferDetailDto;

/** Detalle de la oferta con SKU del catálogo, desviación de precio y acciones permitidas. */
public interface GetOfferUseCase {

    OfferDetailDto get(long id);
}
