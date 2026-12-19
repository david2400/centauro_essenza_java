package com.essenza.draco.modules.marketplace.application.input.plan;

import java.util.List;

import com.essenza.draco.modules.marketplace.application.dto.PlanDtos.PlanDto;

/** Planes publicados que se pueden asignar hoy (buscador del formulario de asignación). */
public interface FindAssignablePlansUseCase {

    List<PlanDto> assignable(String q);
}
