package com.essenza.draco.modules.sales.application.input.storefront;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSetupDtos.SetupDto;

/** Revisión de la configuración de la tienda para el dueño (panel): qué falta para vender y cobrar. */
public interface GetStorefrontSetupUseCase {

    SetupDto setup();
}
