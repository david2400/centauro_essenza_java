package com.essenza.draco.modules.marketplace.application.input.plan;

import com.essenza.draco.modules.marketplace.application.dto.PlanDtos.PlanDto;
import com.essenza.draco.modules.marketplace.application.dto.PlanDtos.SavePlanRequest;

/** Crea un plan en borrador. */
public interface CreatePlanUseCase {

    PlanDto create(SavePlanRequest request);
}
