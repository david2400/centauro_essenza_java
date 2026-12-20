package com.essenza.draco.modules.marketplace.application.services.payout_dispatch;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.domain.dto.PayoutDtos.ProviderBankDto;
import com.essenza.draco.modules.marketplace.application.input.payout_dispatch.ListProviderBanksUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.PayoutStore;
import com.essenza.draco.modules.marketplace.domain.MarketplaceRuleViolation;
import com.essenza.draco.shared.security.ActorProvider;

/** Entidades del proveedor y cuál del catálogo está ligada a cada una. */
@Service
public class ListProviderBanksService implements ListProviderBanksUseCase {

    private final PayoutDispatchSupport support;
    private final PayoutStore store;
    private final ActorProvider actors;

    public ListProviderBanksService(PayoutDispatchSupport support, PayoutStore store, ActorProvider actors) {
        this.support = support;
        this.store = store;
        this.actors = actors;
    }

    @Override
    public List<ProviderBankDto> providerBanks() {
        actors.current().require(MarketplacePermissions.BILLING_MANAGE);
        MarketplaceRuleViolation.check(support.dispatcher.configured(), "La dispersión automática no está configurada.");
        Map<String, Long> linked = new HashMap<>();
        store.banks(true).forEach(b -> {
            if (b.wompiBankId() != null) {
                linked.put(b.wompiBankId(), b.id());
            }
        });
        return support.dispatcher.banks().stream().map(b -> new ProviderBankDto(b.id(), b.name(), b.code(), linked.get(b.id()))).toList();
    }
}
