package com.essenza.draco.modules.marketplace.application.input.assignment;

import com.essenza.draco.modules.marketplace.domain.dto.PlanDtos.AssignPlanRequest;
import com.essenza.draco.modules.marketplace.domain.dto.PlanDtos.AssignmentDto;

/** Asigna un plan a un vendedor externo; los cambios aplican al siguiente ciclo. */
public interface AssignPlanUseCase {

    AssignmentDto assign(long sellerId, AssignPlanRequest request);
}
