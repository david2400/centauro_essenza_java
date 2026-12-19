package com.essenza.draco.modules.shipping_logistics.tariff.application.services.tariff;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.shipping_logistics.tariff.application.dto.TariffDtos.ZoneDto;
import com.essenza.draco.modules.shipping_logistics.tariff.application.input.ListZonesUseCase;
import com.essenza.draco.shared.security.RequestActor;

@Service
public class ListZonesService implements ListZonesUseCase {

    private final TariffSupport support;

    public ListZonesService(TariffSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ZoneDto> zones() {
        RequestActor actor = support.actor();
        return support.store.zones(actor.companyId()).stream()
                .map(z -> TariffSupport.dto(z, support.store.ratesUsingZone(actor.companyId(), z.zone().key()))).toList();
    }
}
