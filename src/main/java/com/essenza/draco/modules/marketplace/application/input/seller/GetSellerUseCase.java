package com.essenza.draco.modules.marketplace.application.input.seller;

import com.essenza.draco.modules.marketplace.application.dto.SellerDtos.SellerDetailDto;

/** Ficha completa del vendedor con documentos, planes y acciones permitidas. */
public interface GetSellerUseCase {

    SellerDetailDto get(long id);
}
