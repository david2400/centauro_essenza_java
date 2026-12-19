package com.essenza.draco.modules.sales.application.services.storefront;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSetupDtos.CheckDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSetupDtos.GatewayDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSetupDtos.MethodDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSetupDtos.SetupDto;
import com.essenza.draco.modules.sales.application.input.storefront.GetStorefrontSetupUseCase;
import com.essenza.draco.modules.sales.application.output.gateway.PaymentGateway;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontReadStore;
import com.essenza.draco.modules.sales.domain.model.payment.GatewayProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Revisión de la configuración de la tienda en línea para el dueño (panel): qué falta para vender y cobrar. */
@Service
public class GetStorefrontSetupService implements GetStorefrontSetupUseCase {

    private final StorefrontSetupSupport support;

    public GetStorefrontSetupService(StorefrontSetupSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public SetupDto setup() {
        RequestActor actor = support.actors.current().requireAny(StorefrontSetupSupport.SALES_VIEW,
                StorefrontSetupSupport.SALES_MANAGE);
        List<CheckDto> checks = new ArrayList<>();

        // 1. Tienda encendida, con empresa y URL de regreso (sin ellas draco responde 404 a la tienda).
        List<String> missing = new ArrayList<>();
        if (!support.requestedEnabled) {
            missing.add("STOREFRONT_ENABLED");
        }
        if (support.companyId == null) {
            missing.add("STOREFRONT_COMPANY_ID");
        }
        if (support.returnUrl == null) {
            missing.add("STOREFRONT_RETURN_URL");
        }
        boolean enabled = missing.isEmpty();
        checks.add(enabled ? StorefrontSetupSupport.ok("STORE_ENABLED", null)
                : StorefrontSetupSupport.error("STORE_ENABLED", String.join(", ", missing)));
        if (support.returnUrl != null && !support.returnUrl.contains("{token}")) {
            checks.add(StorefrontSetupSupport.warn("RETURN_URL_TOKEN", support.returnUrl));
        }

        // 2. La empresa del panel es la de la tienda (si no, lo que se configure aquí no se ve en la tienda).
        boolean sameCompany = support.companyId != null && support.companyId == actor.companyId();
        if (support.companyId != null && !sameCompany) {
            checks.add(StorefrontSetupSupport.warn("OTHER_COMPANY", String.valueOf(support.companyId)));
        }

        // 3. Pasarelas y medios de pago.
        List<GatewayDto> gatewayRows = support.gateways.all().stream()
                .map(g -> new GatewayDto(g.provider().name(), g.configured(), g.environment(),
                        support.gateways.webhookUrl(g.provider())))
                .toList();
        List<MethodDto> methods = support.read.gateways().stream()
                .map(m -> new MethodDto(m.id(), m.name(), m.provider(), support.usable(m.provider())))
                .toList();
        List<MethodDto> usableMethods = methods.stream().filter(MethodDto::usable).toList();
        if (usableMethods.isEmpty()) {
            checks.add(StorefrontSetupSupport.error("NO_PAYMENT_METHOD", null));
        } else {
            checks.add(StorefrontSetupSupport.ok("PAYMENT_METHOD",
                    String.join(", ", usableMethods.stream().map(MethodDto::name).toList())));
        }
        methods.stream().filter(m -> !m.usable())
                .forEach(m -> checks.add(StorefrontSetupSupport.warn("METHOD_WITHOUT_KEYS", m.name() + " (" + m.provider() + ")")));
        if (usableMethods.stream().anyMatch(m -> "SANDBOX".equalsIgnoreCase(m.provider()))) {
            checks.add(StorefrontSetupSupport.warn("SANDBOX_ACTIVE", null));
        }
        support.gateway(GatewayProvider.WOMPI).filter(PaymentGateway::configured).ifPresent(wompi -> {
            checks.add("production".equals(wompi.environment()) ? StorefrontSetupSupport.ok("WOMPI_PRODUCTION", null)
                    : StorefrontSetupSupport.warn("WOMPI_TEST", null));
            String webhook = support.gateways.webhookUrl(GatewayProvider.WOMPI);
            checks.add(StorefrontSetupSupport.isLocal(webhook) ? StorefrontSetupSupport.warn("WEBHOOK_LOCAL", webhook)
                    : StorefrontSetupSupport.ok("WEBHOOK_PUBLIC", webhook));
        });

        // 4. Catálogo visible.
        long visible = enabled && sameCompany ? support.read.search(support.companyId, support.currency,
                new StorefrontReadStore.SearchFilter(null, null, null, null, null), "NEWEST", 0, 1).total() : 0;
        if (enabled && sameCompany) {
            checks.add(visible > 0 ? StorefrontSetupSupport.ok("CATALOG", String.valueOf(visible))
                    : StorefrontSetupSupport.warn("CATALOG_EMPTY", null));
        }

        // 5. Avisos al comprador (centauro_cliente).
        checks.add(support.hooks.enabled() ? StorefrontSetupSupport.ok("CUSTOMER_NOTICES", null)
                : StorefrontSetupSupport.warn("CUSTOMER_NOTICES_OFF", null));

        boolean ready = checks.stream().noneMatch(c -> "ERROR".equals(c.status()));
        return new SetupDto(ready, support.storeName, support.currency, support.companyId, support.returnUrl, visible, gatewayRows,
                methods, checks);
    }
}
