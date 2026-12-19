package com.essenza.draco.modules.sales.application.input.storefront;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.StoreInfoDto;

/** Datos públicos de la tienda: nombre, moneda, medios de pago y envío fijo. */
public interface GetStoreInfoUseCase {

    StoreInfoDto info();
}
