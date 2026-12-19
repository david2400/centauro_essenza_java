package com.essenza.draco.modules.marketplace.application.input.plan;

import com.essenza.draco.modules.marketplace.application.dto.PlanDtos.PlanDto;

/** Borrador de la siguiente versión, copiando las condiciones de esta. */
public interface CreatePlanVersionUseCase {

    PlanDto newVersion(long id, Integer lockVersion);
}
