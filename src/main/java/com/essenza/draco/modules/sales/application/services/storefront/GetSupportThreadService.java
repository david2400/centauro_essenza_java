package com.essenza.draco.modules.sales.application.services.storefront;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSupportDtos.PanelThreadDto;
import com.essenza.draco.modules.sales.application.input.storefront.GetSupportThreadUseCase;
import com.essenza.draco.shared.security.RequestActor;

@Service
public class GetSupportThreadService implements GetSupportThreadUseCase {

    private final SupportMessageSupport support;

    public GetSupportThreadService(SupportMessageSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public PanelThreadDto thread(long orderId) {
        RequestActor actor = support.actors.current().requireAny(SupportMessageSupport.SALES_VIEW, SupportMessageSupport.SALES_MANAGE);
        return support.panelThread(actor.companyId(), orderId);
    }
}
