package com.essenza.draco.modules.sales.application.input.storefront;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.SellerProfileDto;

/** Página pública de un vendedor externo aprobado, sin datos de contacto. */
public interface GetStoreSellerUseCase {

    SellerProfileDto seller(Long sellerId);
}
