package com.essenza.draco.modules.shipping_logistics.tariff.application.input;

import com.essenza.draco.modules.shipping_logistics.tariff.application.dto.TariffDtos.QuoteDto;
import com.essenza.draco.modules.shipping_logistics.tariff.application.dto.TariffDtos.QuoteRequestDto;

/** Simulador del panel: cotiza con artículos del catálogo o paquetes escritos a mano. */
public interface SimulateShippingQuoteUseCase {

    QuoteDto simulate(QuoteRequestDto in);
}
