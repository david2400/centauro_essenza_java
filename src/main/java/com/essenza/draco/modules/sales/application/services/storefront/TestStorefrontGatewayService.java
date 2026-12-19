package com.essenza.draco.modules.sales.application.services.storefront;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSetupDtos.ConnectionTestDto;
import com.essenza.draco.modules.sales.application.input.storefront.TestStorefrontGatewayUseCase;
import com.essenza.draco.modules.sales.application.output.gateway.PaymentGateway;
import com.essenza.draco.modules.sales.domain.model.payment.GatewayProvider;

/** Prueba de conexión de solo lectura con la pasarela (VENTAS.GESTIONAR: consulta un servicio externo). */
@Service
public class TestStorefrontGatewayService implements TestStorefrontGatewayUseCase {

    private final StorefrontSetupSupport support;

    public TestStorefrontGatewayService(StorefrontSetupSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public ConnectionTestDto testGateway(String provider) {
        support.actors.current().require(StorefrontSetupSupport.SALES_MANAGE);
        GatewayProvider code = GatewayProvider.parse(provider);
        PaymentGateway.ConnectionTest test = support.gateway(code).map(PaymentGateway::testConnection)
                .orElse(new PaymentGateway.ConnectionTest(false, false, "La pasarela no está disponible en este servidor.", null));
        return new ConnectionTestDto(code.name(), test.supported(), test.ok(), test.message(), test.merchant());
    }
}
