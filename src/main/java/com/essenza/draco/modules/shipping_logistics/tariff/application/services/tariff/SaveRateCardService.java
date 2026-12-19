package com.essenza.draco.modules.shipping_logistics.tariff.application.services.tariff;

import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.shipping_logistics.tariff.application.dto.TariffDtos.RateCardDto;
import com.essenza.draco.modules.shipping_logistics.tariff.application.dto.TariffDtos.SaveRateCardRequest;
import com.essenza.draco.modules.shipping_logistics.tariff.application.input.SaveRateCardUseCase;
import com.essenza.draco.modules.shipping_logistics.tariff.domain.Tariff;
import com.essenza.draco.modules.shipping_logistics.tariff.domain.Tariff.RateCard;
import com.essenza.draco.modules.shipping_logistics.tariff.domain.TariffRuleViolation;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.security.RequestActor;

@Service
public class SaveRateCardService implements SaveRateCardUseCase {

    private final TariffSupport support;

    public SaveRateCardService(TariffSupport support) {
        this.support = support;
    }

    @Override
    @Transactional
    public RateCardDto saveCard(Long id, SaveRateCardRequest in) {
        RequestActor actor = support.actor();
        if (in == null) {
            throw new TariffRuleViolation("Faltan los datos del tarifario.");
        }
        long company = actor.companyId();
        RateCard current = id == null ? null : support.existingCard(company, id);
        RateCard card = Tariff.checkCard(in.carrierId(), in.name(), in.volumetricDivisor(), in.defaultWeightKg(), in.minCharge(),
                in.insurancePct(), in.insuranceMin(), in.active() == null ? current == null || current.active() : in.active());
        if (!support.store.carrierExists(card.carrierId())) {
            throw new TariffRuleViolation("La transportadora no existe.");
        }
        if (support.store.cardExistsForCarrier(company, card.carrierId(), id)) {
            throw new ConflictException("Esa transportadora ya tiene tarifario. Edítalo en vez de crear otro.");
        }
        Instant now = support.clock.instant();
        long saved;
        if (id == null) {
            saved = support.store.insertCard(company, card, TariffSupport.who(actor), now);
        } else {
            if (!support.store.updateCard(company, id, TariffSupport.requireVersion(in.version()), card, TariffSupport.who(actor), now)) {
                throw TariffSupport.staleCard();
            }
            saved = id;
        }
        support.quotes.invalidate(company);
        return support.dtoOf(company, saved);
    }
}
