package com.essenza.draco.modules.shipping_logistics.tariff.infrastructure.inbound.rest;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/** Tarifario de envíos: tarifarios por transportadora, tarifas por zona, zonas propias y simulador. */
@RestController
@RequestMapping("/shipping_logistics/tariffs")
@Tag(name = "Shipping tariffs", description = "Tarifario de envíos por zona y peso, con ubicaciones del catálogo de parametros")
public class TariffController {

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

    public TariffController(ListRateCardsUseCase listRateCards, SaveRateCardUseCase saveRateCard,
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

    @Operation(summary = "List rate cards", description = "Tarifarios con tarifas y franjas. Menú /logistica/shipping-costs.")
    @GetMapping("/cards")
    public List<RateCardDto> cards() {
        return listRateCards.cards();
    }

    @Operation(summary = "Create rate card", description = "Un tarifario por transportadora. Menú /logistica/shipping-costs.")
    @PostMapping("/cards")
    public ResponseEntity<RateCardDto> createCard(@RequestBody SaveRateCardRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(saveRateCard.saveCard(null, request));
    }

    @Operation(summary = "Update rate card", description = "Requiere la versión leída (409 si otro la cambió). Menú /logistica/shipping-costs.")
    @PutMapping("/cards/{id}")
    public RateCardDto updateCard(@PathVariable long id, @RequestBody SaveRateCardRequest request) {
        return saveRateCard.saveCard(id, request);
    }

    @Operation(summary = "Delete rate card", description = "Borra el tarifario con sus tarifas. Menú /logistica/shipping-costs.")
    @DeleteMapping("/cards/{id}")
    public ResponseEntity<Void> deleteCard(@PathVariable long id) {
        deleteRateCard.deleteCard(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Save zone rate", description = "Crea o reemplaza la tarifa de una zona (LOCAL, REGIONAL, NATIONAL o Z<id>) "
            + "con sus franjas de peso. Menú /logistica/shipping-costs.")
    @PutMapping("/cards/{id}/rates/{zoneKey}")
    public RateCardDto saveRate(@PathVariable long id, @PathVariable String zoneKey, @RequestBody SaveZoneRateRequest request) {
        return saveZoneRate.saveRate(id, zoneKey, request);
    }

    @Operation(summary = "Delete zone rate", description = "Menú /logistica/shipping-costs.")
    @DeleteMapping("/cards/{id}/rates/{zoneKey}")
    public RateCardDto deleteRate(@PathVariable long id, @PathVariable String zoneKey, @RequestParam Long version) {
        return deleteZoneRate.deleteRate(id, zoneKey, version);
    }

    @Operation(summary = "List zones", description = "Zonas propias con sus lugares. Menú /logistica/shipping-costs.")
    @GetMapping("/zones")
    public List<ZoneDto> zones() {
        return listZones.zones();
    }

    @Operation(summary = "Create zone", description = "Un lugar solo puede estar en una zona. Menú /logistica/shipping-costs.")
    @PostMapping("/zones")
    public ResponseEntity<ZoneDto> createZone(@RequestBody SaveZoneRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(saveZone.saveZone(null, request));
    }

    @Operation(summary = "Update zone", description = "Reemplaza los lugares. Menú /logistica/shipping-costs.")
    @PutMapping("/zones/{id}")
    public ZoneDto updateZone(@PathVariable long id, @RequestBody SaveZoneRequest request) {
        return saveZone.saveZone(id, request);
    }

    @Operation(summary = "Delete zone", description = "Solo si ningún tarifario la usa. Menú /logistica/shipping-costs.")
    @DeleteMapping("/zones/{id}")
    public ResponseEntity<Void> deleteZone(@PathVariable long id) {
        deleteZone.deleteZone(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Simulate quote", description = "Cotiza con artículos o paquetes escritos a mano. No guarda nada. Menú /logistica/shipping-costs.")
    @PostMapping("/quote")
    public QuoteDto quote(@RequestBody QuoteRequestDto request) {
        return simulateQuote.simulate(request);
    }

    @Operation(summary = "Coverage gaps", description = "Destinos cotizados que siguen sin tarifa. Menú /logistica/shipping-costs.")
    @GetMapping("/coverage-gaps")
    public List<CoverageGapDto> gaps() {
        return listCoverageGaps.gaps();
    }

    @Operation(summary = "Dismiss coverage gap", description = "Menú /logistica/shipping-costs.")
    @DeleteMapping("/coverage-gaps")
    public ResponseEntity<Void> dismissGap(@RequestParam Long countryId, @RequestParam Long stateId, @RequestParam Long cityId) {
        dismissCoverageGap.dismissGap(countryId, stateId, cityId);
        return ResponseEntity.noContent().build();
    }
}
