package com.essenza.draco.modules.marketplace.application.input.seller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.essenza.draco.modules.marketplace.application.dto.SellerDtos.SellerSummaryDto;
import com.essenza.draco.modules.marketplace.application.port.SellerStore.SellerFilter;

/** Busca vendedores con paginado en servidor. */
public interface SearchSellersUseCase {

    Page<SellerSummaryDto> search(SellerFilter filter, Pageable pageable);
}
