package com.essenza.draco.modules.shipping_logistics.tariff.application.input;

import java.util.List;

import com.essenza.draco.modules.shipping_logistics.tariff.application.dto.TariffDtos.ZoneDto;

/** Zonas propias de la empresa con sus lugares. */
public interface ListZonesUseCase {

    List<ZoneDto> zones();
}
