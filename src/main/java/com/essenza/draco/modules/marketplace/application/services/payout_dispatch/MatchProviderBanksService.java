package com.essenza.draco.modules.marketplace.application.services.payout_dispatch;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.domain.dto.PayoutDtos.BankMatchDto;
import com.essenza.draco.modules.marketplace.domain.dto.PayoutDtos.ProviderBankDto;
import com.essenza.draco.modules.marketplace.application.input.payout_dispatch.MatchProviderBanksUseCase;
import com.essenza.draco.modules.marketplace.application.output.payout.PayoutDispatcher;
import com.essenza.draco.modules.marketplace.application.output.repository.PayoutStore;
import com.essenza.draco.modules.marketplace.domain.MarketplaceRuleViolation;
import com.essenza.draco.shared.security.ActorProvider;

/** Liga por código o nombre las entidades del catálogo que aún no tienen id del proveedor. */
@Service
public class MatchProviderBanksService implements MatchProviderBanksUseCase {

    private final PayoutDispatchSupport support;
    private final PayoutStore store;
    private final ActorProvider actors;

    public MatchProviderBanksService(PayoutDispatchSupport support, PayoutStore store, ActorProvider actors) {
        this.support = support;
        this.store = store;
        this.actors = actors;
    }

    @Override
    public BankMatchDto matchProviderBanks() {
        actors.current().require(MarketplacePermissions.BILLING_MANAGE);
        MarketplaceRuleViolation.check(support.dispatcher.configured(), "La dispersión automática no está configurada.");
        List<PayoutDispatcher.ProviderBank> banks = support.dispatcher.banks();
        Map<String, PayoutDispatcher.ProviderBank> byCode = new HashMap<>();
        Map<String, PayoutDispatcher.ProviderBank> byName = new HashMap<>();
        for (PayoutDispatcher.ProviderBank b : banks) {
            if (b.code() != null && !b.code().isBlank()) {
                byCode.putIfAbsent(b.code().trim(), b);
            }
            if (b.name() != null) {
                byName.putIfAbsent(PayoutDispatchSupport.normalize(b.name()), b);
            }
        }
        return support.tx.execute(s -> {
            int matched = 0;
            List<String> unmatched = new ArrayList<>();
            Map<String, Long> linked = new HashMap<>();
            for (PayoutStore.BankRow row : store.banks(true)) {
                if (row.wompiBankId() != null) {
                    linked.put(row.wompiBankId(), row.id());
                    continue;
                }
                PayoutDispatcher.ProviderBank hit = row.achCode() == null ? null : byCode.get(row.achCode().trim());
                if (hit == null) {
                    hit = byName.get(PayoutDispatchSupport.normalize(row.name()));
                }
                if (hit != null && hit.id() != null && hit.id().matches("[A-Za-z0-9-]{1,40}") && !linked.containsKey(hit.id())) {
                    store.setProviderBankId(row.id(), hit.id());
                    linked.put(hit.id(), row.id());
                    matched++;
                } else if (row.active()) {
                    unmatched.add(row.name());
                }
            }
            List<ProviderBankDto> dto = banks.stream().map(b -> new ProviderBankDto(b.id(), b.name(), b.code(), linked.get(b.id())))
                    .toList();
            return new BankMatchDto(matched, unmatched, dto);
        });
    }
}
