package com.essenza.draco.modules.sales.application.services.storefront;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSupportDtos.OrderClaimRequest;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSupportDtos.OrderSupportDto;
import com.essenza.draco.modules.sales.application.input.storefront.OpenOrderClaimUseCase;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontSupportStore.SubOrderRef;
import com.essenza.draco.modules.sales.domain.model.order.OrderRuleViolation;
import com.essenza.draco.shared.exceptions.ConflictException;

@Service
public class OpenOrderClaimService implements OpenOrderClaimUseCase {

    private final SupportMessageSupport support;

    public OpenOrderClaimService(SupportMessageSupport support) {
        this.support = support;
    }

    @Override
    @Transactional
    public OrderSupportDto claim(String token, OrderClaimRequest request, String clientKey) {
        long company = support.store.storeCompany();
        List<SubOrderRef> orders = support.support.subOrders(support.store.purchaseFor(token, clientKey));
        SubOrderRef order = SupportMessageSupport.pick(orders, request == null ? null : request.orderNumber());
        if (!order.external()) {
            throw new OrderRuleViolation("Lo que vendió la tienda se atiende con una devolución o una PQRS.");
        }
        if (!support.claimLimiter.tryAcquire(SupportMessageSupport.key(clientKey), support.clock.instant())) {
            throw new ConflictException("Abriste muchos reclamos seguidos. Inténtalo más tarde.");
        }
        support.claims.open(company, order.orderId(), request.reason(), request.description());
        return support.view(company, orders);
    }
}
