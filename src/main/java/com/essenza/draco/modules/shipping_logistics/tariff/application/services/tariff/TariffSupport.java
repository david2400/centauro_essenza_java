package com.essenza.draco.modules.shipping_logistics.tariff.application.services.tariff;

import java.time.Clock;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.essenza.draco.modules.shipping_logistics.tariff.domain.dto.TariffDtos.BracketDto;
import com.essenza.draco.modules.shipping_logistics.tariff.domain.dto.TariffDtos.OptionDto;
import com.essenza.draco.modules.shipping_logistics.tariff.domain.dto.TariffDtos.PieceDto;
import com.essenza.draco.modules.shipping_logistics.tariff.domain.dto.TariffDtos.PlaceDto;
import com.essenza.draco.modules.shipping_logistics.tariff.domain.dto.TariffDtos.QuoteDto;
import com.essenza.draco.modules.shipping_logistics.tariff.domain.dto.TariffDtos.RateCardDto;
import com.essenza.draco.modules.shipping_logistics.tariff.domain.dto.TariffDtos.ZoneDto;
import com.essenza.draco.modules.shipping_logistics.tariff.domain.dto.TariffDtos.ZoneRateDto;
import com.essenza.draco.modules.shipping_logistics.tariff.application.output.repository.TariffStore;
import com.essenza.draco.modules.shipping_logistics.tariff.application.output.repository.TariffStore.Actor;
import com.essenza.draco.modules.shipping_logistics.tariff.application.output.repository.TariffStore.Audit;
import com.essenza.draco.modules.shipping_logistics.tariff.application.output.repository.TariffStore.LabeledPlace;
import com.essenza.draco.modules.shipping_logistics.tariff.application.output.repository.TariffStore.ZoneView;
import com.essenza.draco.modules.shipping_logistics.tariff.application.services.ShippingQuoteService;
import com.essenza.draco.modules.shipping_logistics.tariff.domain.Tariff;
import com.essenza.draco.modules.shipping_logistics.tariff.domain.Tariff.Place;
import com.essenza.draco.modules.shipping_logistics.tariff.domain.Tariff.RateCard;
import com.essenza.draco.modules.shipping_logistics.tariff.domain.TariffEngine.Piece;
import com.essenza.draco.modules.shipping_logistics.tariff.domain.TariffRuleViolation;
import com.essenza.draco.shared.common.logistics.ShippingQuotes;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.exceptions.NotFoundException;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.MenuAccess;
import com.essenza.draco.shared.security.RequestActor;

/**
 * Lógica compartida de la administración del tarifario: acceso por el menú asignado, control de
 * versión, lugares de las zonas y armado de DTO. La empresa sale del token, nunca del navegador.
 */
@Service
public class TariffSupport {

    /** Menú del tarifario en access_control: quien lo tenga asignado puede consultarlo y administrarlo. */
    public static final String MENU = com.essenza.draco.shared.security.Menus.SHIPPING_COSTS;
    static final int MAX_PLACES = 500;
    static final int MAX_PIECES = 50;

    final TariffStore store;
    final ShippingQuoteService quotes;
    final ActorProvider actors;
    final MenuAccess menus;
    final Clock clock;

    public TariffSupport(TariffStore store, ShippingQuoteService quotes, ActorProvider actors, MenuAccess menus,
                         @Qualifier("marketplaceClock") Clock clock) {
        this.store = store;
        this.quotes = quotes;
        this.actors = actors;
        this.menus = menus;
        this.clock = clock;
    }

    /** Usuario con el menú del tarifario asignado (empresa del token). */
    RequestActor actor() {
        RequestActor actor = actors.current();
        menus.requireAny(MENU);
        return actor;
    }

    void requireZone(long company, String zoneKey) {
        if (Tariff.isRoute(zoneKey)) {
            return;
        }
        long zoneId = Long.parseLong(zoneKey.substring(Tariff.ZONE_PREFIX.length()));
        existingZone(company, zoneId);
    }

    RateCard existingCard(long company, long id) {
        return store.card(company, id).orElseThrow(() -> new NotFoundException("Tarifario no encontrado: " + id));
    }

    ZoneView existingZone(long company, long id) {
        return store.zone(company, id).orElseThrow(() -> new NotFoundException("Zona no encontrada: " + id));
    }

    static long requireVersion(Long version) {
        if (version == null) {
            throw new TariffRuleViolation("Falta la versión del registro que estabas editando.");
        }
        return version;
    }

    static ConflictException staleCard() {
        return new ConflictException("Otra persona cambió este tarifario mientras lo editabas. Recarga y vuelve a intentar.");
    }

    static Actor who(RequestActor actor) {
        return new Actor(actor.userId(), actor.displayName());
    }

    Map<String, String> zoneNames(long company) {
        Map<String, String> names = new LinkedHashMap<>();
        store.zones(company).forEach(z -> names.put(z.zone().key(), z.zone().name()));
        return names;
    }

    RateCardDto dtoOf(long company, long id) {
        return dto(existingCard(company, id), store.cardAudits(company).get(id), zoneNames(company));
    }

    static RateCardDto dto(RateCard c, Audit audit, Map<String, String> zoneNames) {
        List<ZoneRateDto> rates = c.rates().stream().map(r -> new ZoneRateDto(r.zoneKey(), zoneNames.get(r.zoneKey()), r.minDays(),
                r.maxDays(), r.freeFrom(), r.active(), r.brackets().stream()
                        .map(b -> new BracketDto(b.minKg(), b.maxKg(), b.price(), b.perKgOver())).toList())).toList();
        return new RateCardDto(c.id(), c.carrierId(), c.carrierName(), c.name(), c.volumetricDivisor(), c.defaultWeightKg(),
                c.minCharge(), c.insurancePct(), c.insuranceMin(), c.active(), c.version(), rates,
                audit == null ? null : audit.updatedByName(), audit == null ? null : audit.updatedAt());
    }

    static ZoneDto dto(ZoneView z, int ratesCount) {
        return new ZoneDto(z.zone().id(), z.zone().code(), z.zone().name(), z.description(), z.zone().active(), z.version(),
                z.zone().key(), z.places().stream().map(p -> new PlaceDto(p.place().countryId(), p.place().stateId(), p.place().cityId(),
                        p.label())).toList(), ratesCount, z.audit() == null ? null : z.audit().updatedByName(),
                z.audit() == null ? null : z.audit().updatedAt());
    }

    static QuoteDto quoteDto(ShippingQuotes.QuoteResult r) {
        return new QuoteDto(r.zoneKey(), r.zoneName(), r.originWarehouseId(), r.covered(), r.options().stream()
                .map(o -> new OptionDto(o.rateCardId(), o.carrierId(), o.carrierName(), o.zoneKey(), o.zoneName(), o.actualKg(),
                        o.volumetricKg(), o.chargeableKg(), o.weightEstimated(), o.freight(), o.insurance(), o.total(), o.free(),
                        o.minDays(), o.maxDays(), o.deliveryFrom(), o.deliveryTo()))
                .toList());
    }

    static List<Piece> pieces(List<PieceDto> in) {
        if (in.size() > MAX_PIECES) {
            throw new TariffRuleViolation("Máximo " + MAX_PIECES + " paquetes en el simulador.");
        }
        List<Piece> pieces = new ArrayList<>();
        for (PieceDto p : in) {
            if (p == null) {
                continue;
            }
            int qty = p.quantity() == null ? 1 : p.quantity();
            if (qty < 1 || qty > 10_000) {
                throw new TariffRuleViolation("Cantidad de paquetes no válida.");
            }
            pieces.add(new Piece(p.weightKg(), p.lengthCm(), p.widthCm(), p.heightCm(), qty));
        }
        return pieces;
    }

    static List<LabeledPlace> places(List<PlaceDto> in) {
        if (in == null || in.isEmpty()) {
            throw new TariffRuleViolation("Agrega al menos un lugar (país, departamento o ciudad) a la zona.");
        }
        if (in.size() > MAX_PLACES) {
            throw new TariffRuleViolation("Máximo " + MAX_PLACES + " lugares por zona.");
        }
        Set<String> seen = new HashSet<>();
        List<LabeledPlace> result = new ArrayList<>();
        for (PlaceDto p : in) {
            if (p == null) {
                continue;
            }
            Place place = Place.of(p.countryId(), p.stateId(), p.cityId());
            if (seen.add(place.key())) {
                result.add(new LabeledPlace(place, Tariff.text(p.label(), 250)));
            }
        }
        return result;
    }
}
