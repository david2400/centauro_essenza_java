package com.essenza.draco.modules.marketplace.application.input.consignment;

import com.essenza.draco.modules.marketplace.application.dto.ConsignmentDtos.StockStatsDto;

/** Totales de la consignación de la empresa. */
public interface GetConsignmentStatsUseCase {

    StockStatsDto stats();
}
