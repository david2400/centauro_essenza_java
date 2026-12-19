package com.essenza.draco.modules.marketplace.application.input.plan;

import com.essenza.draco.modules.marketplace.application.dto.PlanDtos.PlanDto;

/** Detalle de un plan. */
public interface GetPlanUseCase {

    PlanDto get(long id);
}
