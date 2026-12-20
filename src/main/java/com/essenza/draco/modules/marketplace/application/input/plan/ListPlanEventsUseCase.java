package com.essenza.draco.modules.marketplace.application.input.plan;

import java.util.List;

import com.essenza.draco.modules.marketplace.domain.dto.PlanDtos.PlanEventDto;

/** Auditoría de un plan. */
public interface ListPlanEventsUseCase {

    List<PlanEventDto> events(long id);
}
