package com.essenza.draco.modules.sales.infrastructure.inbound.rest;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSetupDtos.ConnectionTestDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSetupDtos.SetupDto;
import com.essenza.draco.modules.sales.application.input.storefront.GetStorefrontSetupUseCase;
import com.essenza.draco.modules.sales.application.input.storefront.TestStorefrontGatewayUseCase;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/** Configuración de la tienda en línea para el dueño (panel). Requiere token; nunca expone llaves. */
@RestController
@RequestMapping("/sales/storefront/setup")
@Tag(name = "Storefront setup", description = "Qué falta para vender y cobrar en la tienda en línea")
public class StorefrontSetupController {

    private final GetStorefrontSetupUseCase setupUseCase;
    private final TestStorefrontGatewayUseCase testGateway;

    public StorefrontSetupController(GetStorefrontSetupUseCase setupUseCase, TestStorefrontGatewayUseCase testGateway) {
        this.setupUseCase = setupUseCase;
        this.testGateway = testGateway;
    }

    @Operation(summary = "Estado", description = "Tienda encendida, empresa, medios de pago y pasarelas, webhook, catálogo visible y avisos "
            + "al comprador. VENTAS.VER.")
    @GetMapping
    public SetupDto get() {
        return setupUseCase.setup();
    }

    @Operation(summary = "Probar pasarela", description = "Consulta de solo lectura a la pasarela (no crea cobros). SANDBOX, WOMPI o "
            + "MERCADO_PAGO. VENTAS.GESTIONAR.")
    @PostMapping("/gateways/{provider}/test")
    public ConnectionTestDto test(@PathVariable String provider) {
        return testGateway.testGateway(provider);
    }
}
