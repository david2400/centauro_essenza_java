package com.essenza.draco.modules.shipping_logistics.tariff.application.services.tariff;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.shipping_logistics.tariff.application.dto.TariffDtos.CoverageGapDto;
import com.essenza.draco.modules.shipping_logistics.tariff.application.input.ListCoverageGapsUseCase;
import com.essenza.draco.modules.shipping_logistics.tariff.domain.Tariff.Destination;
import com.essenza.draco.shared.security.RequestActor;

@Service
public class ListCoverageGapsService implements ListCoverageGapsUseCase {

    private final TariffSupport support;

    public ListCoverageGapsService(TariffSupport support) {
        this.support = support;
    }

    /** Destinos cotizados sin cobertura que siguen sin tarifa (los ya cubiertos se omiten). */
    @Override
    @Transactional(readOnly = true)
    public List<CoverageGapDto> gaps() {
        RequestActor actor = support.actor();
        long company = actor.companyId();
        return support.store.misses(company, 100).stream()
                .filter(m -> m.countryId() != null && m.stateId() != null && m.cityId() != null)
                .filter(m -> !support.quotes.covers(company, new Destination(m.countryId(), m.stateId(), m.cityId())))
                .map(m -> new CoverageGapDto(m.countryId(), m.stateId(), m.cityId(), m.label(), m.zoneKey(), m.misses(), m.lastAt()))
                .toList();
    }
}
