package com.essenza.draco.modules.shipping_logistics.tariff.application.input;

import java.util.List;

import com.essenza.draco.modules.shipping_logistics.tariff.application.dto.TariffDtos.CoverageGapDto;

/** Destinos cotizados sin cobertura que siguen sin tarifa. */
public interface ListCoverageGapsUseCase {

    List<CoverageGapDto> gaps();
}
