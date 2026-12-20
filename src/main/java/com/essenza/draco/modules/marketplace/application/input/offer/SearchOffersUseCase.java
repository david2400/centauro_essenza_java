package com.essenza.draco.modules.marketplace.application.input.offer;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.essenza.draco.modules.marketplace.domain.dto.OfferDtos.OfferSummaryDto;
import com.essenza.draco.modules.marketplace.application.output.repository.OfferStore.OfferFilter;

/** Busca ofertas con paginado en servidor. */
public interface SearchOffersUseCase {

    Page<OfferSummaryDto> search(OfferFilter filter, Pageable pageable);
}
