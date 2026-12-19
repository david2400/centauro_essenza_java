package com.essenza.draco.modules.shipping_logistics.tariff.application.input;

import com.essenza.draco.modules.shipping_logistics.tariff.application.dto.TariffDtos.RateCardDto;
import com.essenza.draco.modules.shipping_logistics.tariff.application.dto.TariffDtos.SaveZoneRateRequest;

/** Crea o reemplaza la tarifa de una zona (con todas sus franjas) en un solo paso. */
public interface SaveZoneRateUseCase {

    RateCardDto saveRate(long cardId, String zoneKey, SaveZoneRateRequest in);
}
