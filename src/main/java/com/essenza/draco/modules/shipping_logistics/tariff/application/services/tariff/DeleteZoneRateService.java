package com.essenza.draco.modules.shipping_logistics.tariff.application.services.tariff;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.shipping_logistics.tariff.application.dto.TariffDtos.RateCardDto;
import com.essenza.draco.modules.shipping_logistics.tariff.application.input.DeleteZoneRateUseCase;
import com.essenza.draco.modules.shipping_logistics.tariff.domain.Tariff;
import com.essenza.draco.shared.exceptions.NotFoundException;
import com.essenza.draco.shared.security.RequestActor;

@Service
public class DeleteZoneRateService implements DeleteZoneRateUseCase {

    private final TariffSupport support;

    public DeleteZoneRateService(TariffSupport support) {
        this.support = support;
    }

    @Override
    @Transactional
    public RateCardDto deleteRate(long cardId, String zoneKey, Long version) {
        RequestActor actor = support.actor();
        long company = actor.companyId();
        support.existingCard(company, cardId);
        String key = Tariff.checkZoneKey(zoneKey);
        if (!support.store.touchCard(company, cardId, TariffSupport.requireVersion(version), TariffSupport.who(actor),
                support.clock.instant())) {
            throw TariffSupport.staleCard();
        }
        if (!support.store.deleteRate(cardId, key)) {
            throw new NotFoundException("El tarifario no tiene tarifa para esa zona.");
        }
        support.quotes.invalidate(company);
        return support.dtoOf(company, cardId);
    }
}
