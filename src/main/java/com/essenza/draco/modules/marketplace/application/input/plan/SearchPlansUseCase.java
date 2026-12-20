package com.essenza.draco.modules.marketplace.application.input.plan;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.essenza.draco.modules.marketplace.domain.dto.PlanDtos.PlanDto;
import com.essenza.draco.modules.marketplace.application.output.repository.PlanStore.PlanFilter;

/** Busca planes con paginado en servidor. */
public interface SearchPlansUseCase {

    Page<PlanDto> search(PlanFilter filter, Pageable pageable);
}
