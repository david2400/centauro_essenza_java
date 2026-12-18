package com.essenza.draco.modules.marketplace.application.input.seller;

import com.essenza.draco.modules.marketplace.application.dto.SellerDtos.SaveSellerRequest;
import com.essenza.draco.modules.marketplace.application.dto.SellerDtos.SellerDetailDto;

/** Reemplaza ficha y contactos con control de versión. */
public interface UpdateSellerUseCase {

    SellerDetailDto update(long id, SaveSellerRequest request);
}
