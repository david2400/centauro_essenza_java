package com.essenza.draco.modules.sales.application.services.storefront;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.OrderViewDto;
import com.essenza.draco.modules.sales.application.input.storefront.GetStoreOrderUseCase;
import com.essenza.draco.shared.security.ActorScope;

@Service
public class GetStoreOrderService implements GetStoreOrderUseCase {

    private final StorefrontSupport support;

    public GetStoreOrderService(StorefrontSupport support) {
        this.support = support;
    }

    /** Estado del pedido por el enlace privado. */
    @Override
    @Transactional(readOnly = true)
    public OrderViewDto order(String token, String clientKey) {
        long company = support.company();
        long purchaseId = support.purchaseOf(token, company, clientKey);
        return ActorScope.runAs(StorefrontSupport.actor(company), () -> support.view(support.getPurchase.get(purchaseId)));
    }
}
