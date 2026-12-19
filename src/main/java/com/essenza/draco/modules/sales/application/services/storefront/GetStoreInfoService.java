package com.essenza.draco.modules.sales.application.services.storefront;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.PaymentOptionDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.StoreInfoDto;
import com.essenza.draco.modules.sales.application.input.storefront.GetStoreInfoUseCase;
import com.essenza.draco.modules.sales.domain.model.storefront.StorefrontRules;

@Service
public class GetStoreInfoService implements GetStoreInfoUseCase {

    private final StorefrontSupport support;

    public GetStoreInfoService(StorefrontSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public StoreInfoDto info() {
        support.company();
        return new StoreInfoDto(support.storeName, support.currency, support.payableGateways().stream()
                .map(g -> new PaymentOptionDto(g.id(), g.name(), g.provider())).toList(),
                StorefrontRules.DOC_TYPES.stream().sorted().toList(), support.shipping);
    }
}
