package com.essenza.draco.modules.marketplace.application.service.payout;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.BankDto;
import com.essenza.draco.modules.marketplace.application.input.payout.ListBanksUseCase;
import com.essenza.draco.shared.security.RequestActor;

/** Entidades activas (para elegir); con includeInactive también las desactivadas (para administrarlas). */
@Service
public class ListBanksService implements ListBanksUseCase {

    private final PayoutSupport support;

    public ListBanksService(PayoutSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public List<BankDto> banks(boolean includeInactive) {
        RequestActor actor = support.view();
        boolean all = includeInactive && actor.has(MarketplacePermissions.BILLING_MANAGE);
        return support.store.banks(all).stream().map(PayoutFormatSupport::bankDto).toList();
    }
}
