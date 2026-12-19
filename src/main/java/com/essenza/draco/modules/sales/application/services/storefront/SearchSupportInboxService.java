package com.essenza.draco.modules.sales.application.services.storefront;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.PageDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSupportDtos.SupportThreadDto;
import com.essenza.draco.modules.sales.application.input.storefront.SearchSupportInboxUseCase;
import com.essenza.draco.shared.security.RequestActor;

@Service
public class SearchSupportInboxService implements SearchSupportInboxUseCase {

    private final SupportMessageSupport support;

    public SearchSupportInboxService(SupportMessageSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public PageDto<SupportThreadDto> inbox(boolean awaiting, int page) {
        RequestActor actor = support.actors.current().requireAny(SupportMessageSupport.SALES_VIEW, SupportMessageSupport.SALES_MANAGE);
        int p = Math.max(0, Math.min(page, 500));
        var found = support.support.threads(actor.companyId(), awaiting, p * SupportMessageSupport.PANEL_PAGE,
                SupportMessageSupport.PANEL_PAGE);
        return new PageDto<>(found.rows().stream().map(SupportMessageSupport::summary).toList(), p, SupportMessageSupport.PANEL_PAGE,
                found.total());
    }
}
