package com.essenza.draco.modules.marketplace.application.input.plan;

import com.essenza.draco.modules.marketplace.domain.dto.PlanDtos.PlanDto;
import com.essenza.draco.modules.marketplace.domain.dto.PlanDtos.SavePlanRequest;

/** Edita un plan en borrador. */
public interface UpdatePlanUseCase {

    PlanDto update(long id, SavePlanRequest request);
}
