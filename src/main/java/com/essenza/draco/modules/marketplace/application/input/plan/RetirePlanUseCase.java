package com.essenza.draco.modules.marketplace.application.input.plan;

import com.essenza.draco.modules.marketplace.application.dto.PlanDtos.PlanDto;

/** Retira el plan; las asignaciones existentes se conservan. */
public interface RetirePlanUseCase {

    PlanDto retire(long id, Integer lockVersion);
}
