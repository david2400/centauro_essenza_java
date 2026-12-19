package com.essenza.draco.modules.shipping_logistics.tariff.application.input;

import com.essenza.draco.modules.shipping_logistics.tariff.application.dto.TariffDtos.SaveZoneRequest;
import com.essenza.draco.modules.shipping_logistics.tariff.application.dto.TariffDtos.ZoneDto;

/** Crea o edita una zona; un lugar solo puede estar en una zona. */
public interface SaveZoneUseCase {

    ZoneDto saveZone(Long id, SaveZoneRequest in);
}
