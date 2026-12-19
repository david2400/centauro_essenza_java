package com.essenza.draco.modules.shipping_logistics.tariff.application.input;

import com.essenza.draco.modules.shipping_logistics.tariff.application.dto.TariffDtos.RateCardDto;

/** Quita la tarifa de una zona del tarifario. */
public interface DeleteZoneRateUseCase {

    RateCardDto deleteRate(long cardId, String zoneKey, Long version);
}
