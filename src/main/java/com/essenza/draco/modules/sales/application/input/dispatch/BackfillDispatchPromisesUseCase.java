package com.essenza.draco.modules.sales.application.input.dispatch;

import com.essenza.draco.modules.sales.domain.dto.dispatch.DispatchDtos.BackfillResultDto;

/** Recalcula las fechas compromiso de las órdenes activas (idempotente). */
public interface BackfillDispatchPromisesUseCase {

    BackfillResultDto backfill();
}
