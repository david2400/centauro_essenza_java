package com.essenza.draco.modules.sales.application.services.storefront;

import java.util.function.Function;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.purchase.PurchaseDtos.CreatePurchaseRequest;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.BuyerInput;
import com.essenza.draco.modules.sales.application.input.storefront.PlaceStoreOrderUseCase;
import com.essenza.draco.modules.sales.application.services.storefront.StorefrontService.PlacedOrder;
import com.essenza.draco.modules.sales.domain.model.order.OrderRuleViolation;
import com.essenza.draco.modules.sales.domain.model.storefront.StorefrontRules.Buyer;
import com.essenza.draco.shared.exceptions.ConflictException;

@Service
public class PlaceStoreOrderService implements PlaceStoreOrderUseCase {

    private final StorefrontSupport support;

    public PlaceStoreOrderService(StorefrontSupport support) {
        this.support = support;
    }

    /**
     * Compra armada por otro flujo de la tienda (p. ej. reservar un servicio): pasa por el mismo límite de intentos,
     * términos, validación del comprador y medio de pago que el carrito, y deja el enlace privado y el link de pago.
     * {@code order} recibe el comprador validado y devuelve la compra a crear.
     */
    @Override
    @Transactional
    public PlacedOrder place(BuyerInput buyerInput, Boolean acceptTerms, Long paymentMethodId, String clientKey,
                             Function<Buyer, CreatePurchaseRequest> order) {
        long company = support.company();
        if (!support.checkoutLimiter.tryAcquire(clientKey, support.clock.instant())) {
            throw new ConflictException("Demasiados intentos de compra. Espera un momento e inténtalo de nuevo.");
        }
        if (!Boolean.TRUE.equals(acceptTerms)) {
            throw new OrderRuleViolation("Debes aceptar los términos y la política de datos.");
        }
        Buyer buyer = StorefrontSupport.buyer(buyerInput);
        Long method = support.gateway(paymentMethodId);
        return support.open(company, buyer, order.apply(buyer), method);
    }
}
