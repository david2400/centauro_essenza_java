package com.essenza.draco.modules.sales.application.input.storefront;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSetupDtos.ConnectionTestDto;

/** Prueba de conexión de solo lectura con la pasarela (no crea cobros). */
public interface TestStorefrontGatewayUseCase {

    ConnectionTestDto testGateway(String provider);
}
