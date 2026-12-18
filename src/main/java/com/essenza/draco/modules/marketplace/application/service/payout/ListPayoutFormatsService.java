package com.essenza.draco.modules.marketplace.application.service.payout;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.FormatDto;
import com.essenza.draco.modules.marketplace.application.input.payout.ListPayoutFormatsUseCase;
import com.essenza.draco.shared.security.RequestActor;

/** Genérico + los formatos configurados (con includeInactive también los desactivados, solo GESTIONAR). */
@Service
public class ListPayoutFormatsService implements ListPayoutFormatsUseCase {

    private final PayoutSupport support;

    public ListPayoutFormatsService(PayoutSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public List<FormatDto> formats(boolean includeInactive) {
        RequestActor actor = support.view();
        List<FormatDto> result = new ArrayList<>();
        result.add(PayoutFormatSupport.genericFormat());
        support.store.formats(includeInactive && actor.has(MarketplacePermissions.BILLING_MANAGE))
                .forEach(f -> result.add(PayoutFormatSupport.formatDto(f)));
        return result;
    }
}
