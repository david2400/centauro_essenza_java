package com.essenza.draco.modules.sales.application.services.storefront;

import java.util.Locale;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSetupDtos.CheckDto;
import com.essenza.draco.modules.sales.application.output.gateway.PaymentGateway;
import com.essenza.draco.modules.sales.application.output.gateway.PaymentGateways;
import com.essenza.draco.modules.sales.application.output.storefront.ClienteHookSender;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontReadStore;
import com.essenza.draco.modules.sales.domain.model.payment.GatewayProvider;
import com.essenza.draco.shared.security.ActorProvider;

/**
 * Configuración compartida de la revisión de la tienda: valores del servidor, medios de pago y ayudas de los
 * chequeos. Nunca expone llaves ni secretos.
 */
@Service
public class StorefrontSetupSupport {

    static final String SALES_VIEW = "VENTAS.VER";
    static final String SALES_MANAGE = "VENTAS.GESTIONAR";

    final ActorProvider actors;
    final StorefrontReadStore read;
    final PaymentGateways gateways;
    final ClienteHookSender hooks;
    final boolean requestedEnabled;
    final Long companyId;
    final String storeName;
    final String currency;
    final String returnUrl;

    public StorefrontSetupSupport(ActorProvider actors, StorefrontReadStore read, PaymentGateways gateways, ClienteHookSender hooks,
                                  @Value("${essenza.storefront.enabled:false}") boolean enabled,
                                  @Value("${essenza.storefront.company-id:}") String companyId,
                                  @Value("${essenza.storefront.store-name:Tienda en línea}") String storeName,
                                  @Value("${essenza.marketplace.catalog-currency:COP}") String currency,
                                  @Value("${essenza.storefront.return-url:}") String returnUrl) {
        this.actors = actors;
        this.read = read;
        this.gateways = gateways;
        this.hooks = hooks;
        this.requestedEnabled = enabled;
        this.companyId = parseCompany(companyId);
        this.storeName = storeName == null || storeName.isBlank() ? "Tienda en línea" : storeName.strip();
        this.currency = currency == null ? "COP" : currency.strip().toUpperCase(Locale.ROOT);
        this.returnUrl = returnUrl == null || returnUrl.isBlank() ? null : returnUrl.strip();
    }

    boolean usable(String provider) {
        return GatewayProvider.tryParse(provider).flatMap(this::gateway).map(PaymentGateway::configured).orElse(false);
    }

    Optional<PaymentGateway> gateway(GatewayProvider provider) {
        return gateways.find(provider);
    }

    public static boolean isLocal(String url) {
        if (url == null) {
            return true;
        }
        String host = url.replaceFirst("^https?://", "").split("[/:]")[0].toLowerCase(Locale.ROOT);
        return host.equals("localhost") || host.startsWith("127.") || host.equals("0.0.0.0") || host.endsWith(".local")
                || host.startsWith("192.168.") || host.startsWith("10.");
    }

    static CheckDto ok(String code, String detail) {
        return new CheckDto(code, "OK", detail);
    }

    static CheckDto warn(String code, String detail) {
        return new CheckDto(code, "WARN", detail);
    }

    static CheckDto error(String code, String detail) {
        return new CheckDto(code, "ERROR", detail);
    }

    private static Long parseCompany(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Long.valueOf(value.strip());
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
