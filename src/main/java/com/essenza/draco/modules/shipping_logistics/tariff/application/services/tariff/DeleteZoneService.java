package com.essenza.draco.modules.shipping_logistics.tariff.application.services.tariff;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.shipping_logistics.tariff.application.input.DeleteZoneUseCase;
import com.essenza.draco.modules.shipping_logistics.tariff.application.output.repository.TariffStore.ZoneView;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.security.RequestActor;

@Service
public class DeleteZoneService implements DeleteZoneUseCase {

    private final TariffSupport support;

    public DeleteZoneService(TariffSupport support) {
        this.support = support;
    }

    @Override
    @Transactional
    public void deleteZone(long id) {
        RequestActor actor = support.actor();
        long company = actor.companyId();
        ZoneView view = support.existingZone(company, id);
        int used = support.store.ratesUsingZone(company, view.zone().key());
        if (used > 0) {
            throw new ConflictException("La zona tiene tarifas en " + used + " tarifario(s). Bórralas antes, o desactiva la zona.");
        }
        support.store.deleteZone(company, id);
        support.quotes.invalidate(company);
    }
}
