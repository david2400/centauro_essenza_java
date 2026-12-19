package com.essenza.draco.modules.marketplace.application.input.dispute;

import com.essenza.draco.modules.marketplace.application.dto.DisputeDtos.DisputeStatsDto;

/** Totales de reclamos de la empresa. */
public interface GetDisputeStatsUseCase {

    DisputeStatsDto stats();
}
