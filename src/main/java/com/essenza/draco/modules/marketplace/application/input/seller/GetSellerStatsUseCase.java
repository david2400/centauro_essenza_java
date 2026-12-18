package com.essenza.draco.modules.marketplace.application.input.seller;

import com.essenza.draco.modules.marketplace.application.dto.SellerDtos.SellerStatsDto;

/** Totales de vendedores por estado y tipo. */
public interface GetSellerStatsUseCase {

    SellerStatsDto stats();
}
