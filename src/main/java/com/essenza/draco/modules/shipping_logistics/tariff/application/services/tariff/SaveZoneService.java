package com.essenza.draco.modules.shipping_logistics.tariff.application.services.tariff;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.shipping_logistics.tariff.domain.dto.TariffDtos.SaveZoneRequest;
import com.essenza.draco.modules.shipping_logistics.tariff.domain.dto.TariffDtos.ZoneDto;
import com.essenza.draco.modules.shipping_logistics.tariff.application.input.SaveZoneUseCase;
import com.essenza.draco.modules.shipping_logistics.tariff.application.output.repository.TariffStore.LabeledPlace;
import com.essenza.draco.modules.shipping_logistics.tariff.application.output.repository.TariffStore.ZoneView;
import com.essenza.draco.modules.shipping_logistics.tariff.domain.Tariff;
import com.essenza.draco.modules.shipping_logistics.tariff.domain.TariffRuleViolation;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.security.RequestActor;

@Service
public class SaveZoneService implements SaveZoneUseCase {

    private final TariffSupport support;

    public SaveZoneService(TariffSupport support) {
        this.support = support;
    }

    @Override
    @Transactional
    public ZoneDto saveZone(Long id, SaveZoneRequest in) {
        RequestActor actor = support.actor();
        if (in == null) {
            throw new TariffRuleViolation("Faltan los datos de la zona.");
        }
        long company = actor.companyId();
        if (id != null) {
            support.existingZone(company, id);
        }
        String code = Tariff.code(in.code());
        String name = Tariff.text(in.name(), 120);
        if (name == null) {
            throw new TariffRuleViolation("La zona necesita un nombre.");
        }
        String description = Tariff.text(in.description(), 300);
        List<LabeledPlace> places = TariffSupport.places(in.places());
        if (support.store.zoneCodeTaken(company, code, id)) {
            throw new ConflictException("Ya hay una zona con el código " + code + ".");
        }
        support.store.placeOwner(company, places.stream().map(p -> p.place().key()).toList(), id).ifPresent(owner -> {
            throw new ConflictException("Ese lugar ya está en la zona " + owner + ". Un lugar solo puede estar en una zona.");
        });
        boolean active = in.active() == null || in.active();
        Instant now = support.clock.instant();
        long saved;
        if (id == null) {
            saved = support.store.insertZone(company, code, name, description, active, TariffSupport.who(actor), now);
        } else {
            if (!support.store.updateZone(company, id, TariffSupport.requireVersion(in.version()), code, name, description, active,
                    TariffSupport.who(actor), now)) {
                throw new ConflictException("Otra persona cambió esta zona mientras la editabas. Recarga y vuelve a intentar.");
            }
            saved = id;
        }
        support.store.replacePlaces(company, saved, places);
        support.quotes.invalidate(company);
        ZoneView view = support.existingZone(company, saved);
        return TariffSupport.dto(view, support.store.ratesUsingZone(company, view.zone().key()));
    }
}
