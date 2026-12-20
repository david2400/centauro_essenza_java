package com.essenza.draco.modules.shipping_logistics.tariff.application.services.tariff;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.shipping_logistics.tariff.domain.dto.TariffDtos.RateCardDto;
import com.essenza.draco.modules.shipping_logistics.tariff.application.input.ListRateCardsUseCase;
import com.essenza.draco.modules.shipping_logistics.tariff.application.output.repository.TariffStore.Audit;
import com.essenza.draco.shared.security.RequestActor;

@Service
public class ListRateCardsService implements ListRateCardsUseCase {

    private final TariffSupport support;

    public ListRateCardsService(TariffSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RateCardDto> cards() {
        RequestActor actor = support.actor();
        Map<Long, Audit> audits = support.store.cardAudits(actor.companyId());
        Map<String, String> zoneNames = support.zoneNames(actor.companyId());
        return support.store.cards(actor.companyId()).stream().map(c -> TariffSupport.dto(c, audits.get(c.id()), zoneNames)).toList();
    }
}
