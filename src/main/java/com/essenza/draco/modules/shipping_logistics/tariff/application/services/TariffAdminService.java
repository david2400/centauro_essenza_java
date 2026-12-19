package com.essenza.draco.modules.shipping_logistics.tariff.application.services;

import java.time.Clock;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.essenza.draco.modules.shipping_logistics.tariff.application.dto.TariffDtos.CoverageGapDto;
import com.essenza.draco.modules.shipping_logistics.tariff.application.dto.TariffDtos.QuoteDto;
import com.essenza.draco.modules.shipping_logistics.tariff.application.dto.TariffDtos.QuoteRequestDto;
import com.essenza.draco.modules.shipping_logistics.tariff.application.dto.TariffDtos.RateCardDto;
import com.essenza.draco.modules.shipping_logistics.tariff.application.dto.TariffDtos.SaveRateCardRequest;
import com.essenza.draco.modules.shipping_logistics.tariff.application.dto.TariffDtos.SaveZoneRateRequest;
import com.essenza.draco.modules.shipping_logistics.tariff.application.dto.TariffDtos.SaveZoneRequest;
import com.essenza.draco.modules.shipping_logistics.tariff.application.dto.TariffDtos.ZoneDto;
import com.essenza.draco.modules.shipping_logistics.tariff.application.input.DeleteRateCardUseCase;
import com.essenza.draco.modules.shipping_logistics.tariff.application.input.DeleteZoneRateUseCase;
import com.essenza.draco.modules.shipping_logistics.tariff.application.input.DeleteZoneUseCase;
import com.essenza.draco.modules.shipping_logistics.tariff.application.input.DismissCoverageGapUseCase;
import com.essenza.draco.modules.shipping_logistics.tariff.application.input.ListCoverageGapsUseCase;
import com.essenza.draco.modules.shipping_logistics.tariff.application.input.ListRateCardsUseCase;
import com.essenza.draco.modules.shipping_logistics.tariff.application.input.ListZonesUseCase;
import com.essenza.draco.modules.shipping_logistics.tariff.application.input.SaveRateCardUseCase;
import com.essenza.draco.modules.shipping_logistics.tariff.application.input.SaveZoneRateUseCase;
import com.essenza.draco.modules.shipping_logistics.tariff.application.input.SaveZoneUseCase;
import com.essenza.draco.modules.shipping_logistics.tariff.application.input.SimulateShippingQuoteUseCase;
import com.essenza.draco.modules.shipping_logistics.tariff.application.output.TariffStore;
import com.essenza.draco.modules.shipping_logistics.tariff.application.services.tariff.DeleteRateCardService;
import com.essenza.draco.modules.shipping_logistics.tariff.application.services.tariff.DeleteZoneRateService;
import com.essenza.draco.modules.shipping_logistics.tariff.application.services.tariff.DeleteZoneService;
import com.essenza.draco.modules.shipping_logistics.tariff.application.services.tariff.DismissCoverageGapService;
import com.essenza.draco.modules.shipping_logistics.tariff.application.services.tariff.ListCoverageGapsService;
import com.essenza.draco.modules.shipping_logistics.tariff.application.services.tariff.ListRateCardsService;
import com.essenza.draco.modules.shipping_logistics.tariff.application.services.tariff.ListZonesService;
import com.essenza.draco.modules.shipping_logistics.tariff.application.services.tariff.SaveRateCardService;
import com.essenza.draco.modules.shipping_logistics.tariff.application.services.tariff.SaveZoneRateService;
import com.essenza.draco.modules.shipping_logistics.tariff.application.services.tariff.SaveZoneService;
import com.essenza.draco.modules.shipping_logistics.tariff.application.services.tariff.SimulateShippingQuoteService;
import com.essenza.draco.modules.shipping_logistics.tariff.application.services.tariff.TariffSupport;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.MenuAccess;

/**
 * Fachada delegante de la administración del tarifario: la lógica vive en los servicios por
 * operación del paquete {@code tariff} (las anotaciones transaccionales aplican ahí). El constructor
 * crudo existe para las pruebas de integración que arman el servicio a mano; en producción Spring usa
 * el constructor con los servicios por operación.
 */
@Service
public class TariffAdminService {

    /** Menú del tarifario en access_control: quien lo tenga asignado puede consultarlo y administrarlo. */
    public static final String MENU = TariffSupport.MENU;

    private final ListRateCardsUseCase listRateCards;
    private final SaveRateCardUseCase saveRateCard;
    private final DeleteRateCardUseCase deleteRateCard;
    private final SaveZoneRateUseCase saveZoneRate;
    private final DeleteZoneRateUseCase deleteZoneRate;
    private final ListZonesUseCase listZones;
    private final SaveZoneUseCase saveZone;
    private final DeleteZoneUseCase deleteZone;
    private final SimulateShippingQuoteUseCase simulateQuote;
    private final ListCoverageGapsUseCase listCoverageGaps;
    private final DismissCoverageGapUseCase dismissCoverageGap;

    @Autowired
    public TariffAdminService(ListRateCardsUseCase listRateCards, SaveRateCardUseCase saveRateCard,
                              DeleteRateCardUseCase deleteRateCard, SaveZoneRateUseCase saveZoneRate,
                              DeleteZoneRateUseCase deleteZoneRate, ListZonesUseCase listZones, SaveZoneUseCase saveZone,
                              DeleteZoneUseCase deleteZone, SimulateShippingQuoteUseCase simulateQuote,
                              ListCoverageGapsUseCase listCoverageGaps, DismissCoverageGapUseCase dismissCoverageGap) {
        this.listRateCards = listRateCards;
        this.saveRateCard = saveRateCard;
        this.deleteRateCard = deleteRateCard;
        this.saveZoneRate = saveZoneRate;
        this.deleteZoneRate = deleteZoneRate;
        this.listZones = listZones;
        this.saveZone = saveZone;
        this.deleteZone = deleteZone;
        this.simulateQuote = simulateQuote;
        this.listCoverageGaps = listCoverageGaps;
        this.dismissCoverageGap = dismissCoverageGap;
    }

    /** Constructor crudo para las pruebas de integración que arman el servicio a mano. */
    public TariffAdminService(TariffStore store, ShippingQuoteService quotes, ActorProvider actors, MenuAccess menus,
                              @Qualifier("marketplaceClock") Clock clock) {
        TariffSupport support = new TariffSupport(store, quotes, actors, menus, clock);
        this.listRateCards = new ListRateCardsService(support);
        this.saveRateCard = new SaveRateCardService(support);
        this.deleteRateCard = new DeleteRateCardService(support);
        this.saveZoneRate = new SaveZoneRateService(support);
        this.deleteZoneRate = new DeleteZoneRateService(support);
        this.listZones = new ListZonesService(support);
        this.saveZone = new SaveZoneService(support);
        this.deleteZone = new DeleteZoneService(support);
        this.simulateQuote = new SimulateShippingQuoteService(support);
        this.listCoverageGaps = new ListCoverageGapsService(support);
        this.dismissCoverageGap = new DismissCoverageGapService(support);
    }

    public List<RateCardDto> cards() {
        return listRateCards.cards();
    }

    public RateCardDto saveCard(Long id, SaveRateCardRequest in) {
        return saveRateCard.saveCard(id, in);
    }

    public void deleteCard(long id) {
        deleteRateCard.deleteCard(id);
    }

    public RateCardDto saveRate(long cardId, String zoneKey, SaveZoneRateRequest in) {
        return saveZoneRate.saveRate(cardId, zoneKey, in);
    }

    public RateCardDto deleteRate(long cardId, String zoneKey, Long version) {
        return deleteZoneRate.deleteRate(cardId, zoneKey, version);
    }

    public List<ZoneDto> zones() {
        return listZones.zones();
    }

    public ZoneDto saveZone(Long id, SaveZoneRequest in) {
        return saveZone.saveZone(id, in);
    }

    public void deleteZone(long id) {
        deleteZone.deleteZone(id);
    }

    public QuoteDto simulate(QuoteRequestDto in) {
        return simulateQuote.simulate(in);
    }

    public List<CoverageGapDto> gaps() {
        return listCoverageGaps.gaps();
    }

    public void dismissGap(Long countryId, Long stateId, Long cityId) {
        dismissCoverageGap.dismissGap(countryId, stateId, cityId);
    }
}
