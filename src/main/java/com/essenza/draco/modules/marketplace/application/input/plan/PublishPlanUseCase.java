package com.essenza.draco.modules.marketplace.application.input.plan;

import com.essenza.draco.modules.marketplace.application.dto.PlanDtos.PlanDto;

/** Publica el borrador; la versión activa anterior del mismo código queda SUPERSEDED. */
public interface PublishPlanUseCase {

    PlanDto publish(long id, Integer lockVersion);
}
