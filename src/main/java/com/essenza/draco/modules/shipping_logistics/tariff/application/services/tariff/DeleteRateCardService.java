package com.essenza.draco.modules.shipping_logistics.tariff.application.services.tariff;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.shipping_logistics.tariff.application.input.DeleteRateCardUseCase;
import com.essenza.draco.shared.security.RequestActor;

@Service
public class DeleteRateCardService implements DeleteRateCardUseCase {

    private final TariffSupport support;

    public DeleteRateCardService(TariffSupport support) {
        this.support = support;
    }

    @Override
    @Transactional
    public void deleteCard(long id) {
        RequestActor actor = support.actor();
        support.existingCard(actor.companyId(), id);
        support.store.deleteCard(actor.companyId(), id);
        support.quotes.invalidate(actor.companyId());
    }
}
