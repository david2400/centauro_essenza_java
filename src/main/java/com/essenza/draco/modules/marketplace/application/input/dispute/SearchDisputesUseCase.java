package com.essenza.draco.modules.marketplace.application.input.dispute;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.essenza.draco.modules.marketplace.application.dto.DisputeDtos.DisputeSummaryDto;

/** Busca reclamos por estado, vendedor y texto con paginado en servidor. */
public interface SearchDisputesUseCase {

    Page<DisputeSummaryDto> search(String status, Long sellerId, String q, Pageable pageable);
}
