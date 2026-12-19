package com.essenza.draco.modules.shipping_logistics.tariff.application.input;

import java.util.List;

import com.essenza.draco.modules.shipping_logistics.tariff.application.dto.TariffDtos.RateCardDto;

/** Tarifarios de la empresa con sus tarifas y auditoría. */
public interface ListRateCardsUseCase {

    List<RateCardDto> cards();
}
