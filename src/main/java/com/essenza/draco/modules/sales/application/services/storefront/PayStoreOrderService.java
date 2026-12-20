package com.essenza.draco.modules.sales.application.services.storefront;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.payment.StartPurchaseCheckoutDto;
import com.essenza.draco.modules.sales.application.dto.purchase.PurchaseDtos.PurchaseDetailDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.OrderViewDto;
import com.essenza.draco.modules.sales.application.input.storefront.PayStoreOrderUseCase;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.security.ActorScope;

@Service
public class PayStoreOrderService implements PayStoreOrderUseCase {

    private final StorefrontSupport support;

    public PayStoreOrderService(StorefrontSupport support) {
        this.support = support;
    }

    /** Nuevo link de pago por el saldo (el anterior venció o falló). */
    @Override
    @Transactional
    public OrderViewDto pay(String token, Long paymentMethodId, String clientKey) {
        long company = support.company();
        long purchaseId = support.purchaseOf(token, company, clientKey);
        if (!support.checkoutLimiter.tryAcquire(clientKey, support.clock.instant())) {
            throw new ConflictException("Demasiados intentos. Espera un momento e inténtalo de nuevo.");
        }
        Long method = support.gateway(paymentMethodId);
        return ActorScope.runAs(StorefrontSupport.actor(company), () -> {
            PurchaseDetailDto purchase = support.getPurchase.get(purchaseId);
            support.checkout.start(purchaseId, new StartPurchaseCheckoutDto(method, purchase.customerEmail(), support.returnUrl(token)));
            return support.view(support.getPurchase.get(purchaseId));
        });
    }
}
