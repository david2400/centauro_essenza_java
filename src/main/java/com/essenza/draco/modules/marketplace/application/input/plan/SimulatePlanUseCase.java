package com.essenza.draco.modules.marketplace.application.input.plan;

import com.essenza.draco.modules.marketplace.application.dto.PlanDtos.SimulationDto;
import com.essenza.draco.modules.marketplace.application.dto.PlanDtos.SimulationRequest;

/** Simulación con las mismas reglas del cálculo real. No escribe nada. */
public interface SimulatePlanUseCase {

    SimulationDto simulate(long id, SimulationRequest request);
}
