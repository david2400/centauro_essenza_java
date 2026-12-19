package com.essenza.draco.modules.sales.application.services.storefront;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ShippingOptionDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ShippingQuoteDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ShippingRequest;
import com.essenza.draco.modules.sales.application.input.storefront.QuoteStoreShippingUseCase;
import com.essenza.draco.modules.sales.domain.model.order.OrderRuleViolation;
import com.essenza.draco.modules.sales.domain.model.storefront.StorefrontRules;
import com.essenza.draco.modules.sales.domain.model.storefront.StorefrontRules.CartLine;
import com.essenza.draco.shared.exceptions.ConflictException;

@Service
public class QuoteStoreShippingService implements QuoteStoreShippingUseCase {

    private final StorefrontSupport support;

    public QuoteStoreShippingService(StorefrontSupport support) {
        this.support = support;
    }

    /**
     * Opciones de envío para el destino y el carrito (peso y medidas del catálogo, envío gratis según los precios
     * vigentes). Solo para mostrarlas antes de pagar: el checkout vuelve a cotizar y nunca toma el valor del navegador.
     */
    @Override
    @Transactional(readOnly = true)
    public ShippingQuoteDto shipping(ShippingRequest request, String clientKey) {
        long company = support.company();
        if (!support.quoteLimiter.tryAcquire(clientKey, support.clock.instant())) {
            throw new ConflictException("Demasiadas consultas. Espera un momento e inténtalo de nuevo.");
        }
        if (request == null) {
            throw new OrderRuleViolation("Faltan el destino y el carrito.");
        }
        List<CartLine> lines = StorefrontRules.cart(request.lines() == null ? null : request.lines().stream()
                .map(l -> l == null ? null : new CartLine(l.skuId(), l.offerId(), l.quantity() == null ? 0 : l.quantity())).toList());
        List<ShippingOptionDto> options = support.shippingOptions(company, request.countryId(), request.stateId(), request.cityId(),
                StorefrontSupport.label(request.city(), request.state()), lines);
        return new ShippingQuoteDto(!options.isEmpty(), options);
    }
}
