package com.essenza.draco.modules.sales.application.services.storefront;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSetupDtos.ConnectionTestDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSetupDtos.SetupDto;
import com.essenza.draco.modules.sales.application.input.storefront.GetStorefrontSetupUseCase;
import com.essenza.draco.modules.sales.application.input.storefront.TestStorefrontGatewayUseCase;
import com.essenza.draco.modules.sales.application.output.gateway.PaymentGateways;
import com.essenza.draco.modules.sales.application.output.storefront.ClienteHookSender;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontReadStore;
import com.essenza.draco.shared.security.ActorProvider;

/**
 * Fachada delegante de la revisión de la tienda: la lógica vive en los servicios por operación de este paquete.
 * El constructor crudo existe para las pruebas que arman el servicio a mano con la configuración del servidor.
 */
@Service
public class StorefrontSetupService {

    private final GetStorefrontSetupUseCase getSetup;
    private final TestStorefrontGatewayUseCase testGateway;

    @Autowired
    public StorefrontSetupService(GetStorefrontSetupUseCase getSetup, TestStorefrontGatewayUseCase testGateway) {
        this.getSetup = getSetup;
        this.testGateway = testGateway;
    }

    /** Constructor crudo para las pruebas que arman el servicio a mano. */
    public StorefrontSetupService(ActorProvider actors, StorefrontReadStore read, PaymentGateways gateways, ClienteHookSender hooks,
                                  boolean enabled, String companyId, String storeName, String currency, String returnUrl) {
        StorefrontSetupSupport shared = new StorefrontSetupSupport(actors, read, gateways, hooks, enabled, companyId, storeName,
                currency, returnUrl);
        this.getSetup = new GetStorefrontSetupService(shared);
        this.testGateway = new TestStorefrontGatewayService(shared);
    }

    public SetupDto setup() {
        return getSetup.setup();
    }

    public ConnectionTestDto testGateway(String provider) {
        return testGateway.testGateway(provider);
    }

    /** Si la URL apunta a esta misma máquina o a una red interna (el webhook no llegaría desde internet). */
    public static boolean isLocal(String url) {
        return StorefrontSetupSupport.isLocal(url);
    }
}
