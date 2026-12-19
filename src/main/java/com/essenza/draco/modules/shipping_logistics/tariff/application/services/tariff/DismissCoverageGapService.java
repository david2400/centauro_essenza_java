package com.essenza.draco.modules.shipping_logistics.tariff.application.services.tariff;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.shipping_logistics.tariff.application.input.DismissCoverageGapUseCase;
import com.essenza.draco.modules.shipping_logistics.tariff.domain.Tariff.Destination;
import com.essenza.draco.shared.security.RequestActor;

@Service
public class DismissCoverageGapService implements DismissCoverageGapUseCase {

    private final TariffSupport support;

    public DismissCoverageGapService(TariffSupport support) {
        this.support = support;
    }

    @Override
    @Transactional
    public void dismissGap(Long countryId, Long stateId, Long cityId) {
        RequestActor actor = support.actor();
        support.store.clearMiss(actor.companyId(), new Destination(countryId, stateId, cityId));
    }
}
