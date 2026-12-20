package com.essenza.draco.modules.sales.application.input.dispatch;

import com.essenza.draco.modules.sales.domain.dto.dispatch.DispatchDtos.DispatchStatsDto;

/** Totales del tablero de despachos. */
public interface GetDispatchStatsUseCase {

    DispatchStatsDto stats();
}
