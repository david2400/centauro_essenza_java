package com.essenza.draco.modules.marketplace.application.input.seller;

import com.essenza.draco.modules.marketplace.application.dto.SellerDtos.SaveSellerRequest;
import com.essenza.draco.modules.marketplace.application.dto.SellerDtos.SellerDetailDto;

/** Crea un vendedor en borrador. */
public interface CreateSellerUseCase {

    SellerDetailDto create(SaveSellerRequest request);
}
