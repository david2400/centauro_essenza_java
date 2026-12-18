package com.essenza.draco.modules.marketplace.application.input.payout;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.BatchSummaryDto;

/** Busca lotes de pagos por estado con paginado en servidor. */
public interface SearchPayoutBatchesUseCase {

    Page<BatchSummaryDto> search(String status, Pageable pageable);
}
