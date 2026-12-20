package com.essenza.draco.modules.shipping_logistics.tariff.application.input;

import com.essenza.draco.modules.shipping_logistics.tariff.domain.dto.TariffDtos.RateCardDto;
import com.essenza.draco.modules.shipping_logistics.tariff.domain.dto.TariffDtos.SaveRateCardRequest;

/** Crea o edita un tarifario (un solo tarifario por transportadora); invalida la caché de cotización. */
public interface SaveRateCardUseCase {

    RateCardDto saveCard(Long id, SaveRateCardRequest in);
}
