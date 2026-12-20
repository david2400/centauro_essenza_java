package com.essenza.draco.modules.marketplace.application.input.commission;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.essenza.draco.modules.marketplace.domain.dto.BillingDtos.CommissionDto;
import com.essenza.draco.modules.marketplace.application.output.repository.CommissionStore.CommissionFilter;

/** Busca comisiones con paginado en servidor. */
public interface SearchCommissionsUseCase {

    Page<CommissionDto> search(CommissionFilter filter, Pageable pageable);
}
