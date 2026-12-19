package com.essenza.draco.modules.shipping_logistics.tariff.application.services.tariff;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.shipping_logistics.tariff.application.dto.TariffDtos.RateCardDto;
import com.essenza.draco.modules.shipping_logistics.tariff.application.dto.TariffDtos.SaveZoneRateRequest;
import com.essenza.draco.modules.shipping_logistics.tariff.application.input.SaveZoneRateUseCase;
import com.essenza.draco.modules.shipping_logistics.tariff.domain.Tariff;
import com.essenza.draco.modules.shipping_logistics.tariff.domain.Tariff.Bracket;
import com.essenza.draco.modules.shipping_logistics.tariff.domain.Tariff.ZoneRate;
import com.essenza.draco.modules.shipping_logistics.tariff.domain.TariffRuleViolation;
import com.essenza.draco.shared.security.RequestActor;

@Service
public class SaveZoneRateService implements SaveZoneRateUseCase {

    private final TariffSupport support;

    public SaveZoneRateService(TariffSupport support) {
        this.support = support;
    }

    /** Crea o reemplaza la tarifa de una zona (con todas sus franjas) en un solo paso. */
    @Override
    @Transactional
    public RateCardDto saveRate(long cardId, String zoneKey, SaveZoneRateRequest in) {
        RequestActor actor = support.actor();
        if (in == null) {
            throw new TariffRuleViolation("Faltan los datos de la tarifa.");
        }
        long company = actor.companyId();
        support.existingCard(company, cardId);
        List<Bracket> brackets = in.brackets() == null ? List.of()
                : in.brackets().stream().map(b -> b == null ? null : new Bracket(b.minKg(), b.maxKg(), b.price(), b.perKgOver())).toList();
        ZoneRate rate = Tariff.checkRate(zoneKey, in.minDays(), in.maxDays(), in.freeFrom(), in.active() == null || in.active(), brackets);
        support.requireZone(company, rate.zoneKey());
        if (!support.store.touchCard(company, cardId, TariffSupport.requireVersion(in.version()), TariffSupport.who(actor),
                support.clock.instant())) {
            throw TariffSupport.staleCard();
        }
        support.store.saveRate(cardId, rate);
        support.quotes.invalidate(company);
        return support.dtoOf(company, cardId);
    }
}
