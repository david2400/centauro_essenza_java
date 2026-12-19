package com.essenza.draco.modules.sales.application.services.storefront;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSupportDtos.OrderSupportDto;
import com.essenza.draco.modules.sales.application.input.storefront.ViewOrderSupportUseCase;

@Service
public class ViewOrderSupportService implements ViewOrderSupportUseCase {

    private final SupportMessageSupport support;

    public ViewOrderSupportService(SupportMessageSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public OrderSupportDto view(String token, String clientKey) {
        long company = support.store.storeCompany();
        return support.view(company, support.support.subOrders(support.store.purchaseFor(token, clientKey)));
    }
}
