package com.essenza.draco.modules.marketplace.application.input.offer;

import com.essenza.draco.modules.marketplace.application.dto.OfferDtos.OfferStatsDto;

/** Totales de ofertas por estado, opcionalmente de un vendedor. */
public interface GetOfferStatsUseCase {

    OfferStatsDto stats(Long sellerId);
}
