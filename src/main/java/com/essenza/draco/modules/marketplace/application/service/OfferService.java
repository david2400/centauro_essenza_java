package com.essenza.draco.modules.marketplace.application.service;

import java.time.Clock;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.essenza.draco.modules.marketplace.application.dto.OfferDtos.OfferDetailDto;
import com.essenza.draco.modules.marketplace.application.dto.OfferDtos.OfferEventDto;
import com.essenza.draco.modules.marketplace.application.dto.OfferDtos.OfferStatsDto;
import com.essenza.draco.modules.marketplace.application.dto.OfferDtos.OfferSummaryDto;
import com.essenza.draco.modules.marketplace.application.dto.OfferDtos.OfferTransitionRequest;
import com.essenza.draco.modules.marketplace.application.dto.OfferDtos.SaveOfferRequest;
import com.essenza.draco.modules.marketplace.application.port.OfferStore;
import com.essenza.draco.modules.marketplace.application.port.OfferStore.OfferFilter;
import com.essenza.draco.modules.marketplace.application.port.SellerStore;
import com.essenza.draco.modules.marketplace.application.service.offer.CreateOfferService;
import com.essenza.draco.modules.marketplace.application.service.offer.GetOfferService;
import com.essenza.draco.modules.marketplace.application.service.offer.GetOfferStatsService;
import com.essenza.draco.modules.marketplace.application.service.offer.ListOfferEventsService;
import com.essenza.draco.modules.marketplace.application.service.offer.OfferSupport;
import com.essenza.draco.modules.marketplace.application.service.offer.SearchOffersService;
import com.essenza.draco.modules.marketplace.application.service.offer.TransitionOfferService;
import com.essenza.draco.modules.marketplace.application.service.offer.UpdateOfferService;
import com.essenza.draco.shared.common.catalog.SkuPricing;
import com.essenza.draco.shared.security.ActorProvider;

/**
 * Ofertas de vendedores externos sobre SKUs del catálogo y su moderación.
 *
 * <p>Fachada de compatibilidad para las pruebas de integración: compone los servicios por
 * operación de {@code service.offer}. En producción los controladores usan las interfaces
 * de {@code input.offer}.</p>
 */
public class OfferService {

    private final SearchOffersService searchService;
    private final GetOfferStatsService statsService;
    private final GetOfferService getService;
    private final ListOfferEventsService eventsService;
    private final CreateOfferService createService;
    private final UpdateOfferService updateService;
    private final TransitionOfferService transitionService;

    /** Para pruebas sin consignación. */
    public OfferService(OfferStore offers, SellerStore sellers, SkuPricing skus, ActorProvider actors, Clock marketplaceClock,
                        String catalogCurrency, boolean fourEyes) {
        this(offers, sellers, skus, actors, marketplaceClock, catalogCurrency, fourEyes, null);
    }

    public OfferService(OfferStore offers, SellerStore sellers, SkuPricing skus, ActorProvider actors, Clock marketplaceClock,
                        String catalogCurrency, boolean fourEyes, ConsignmentService consignment) {
        OfferSupport support = new OfferSupport(offers, skus, marketplaceClock, catalogCurrency, fourEyes, consignment);
        this.searchService = new SearchOffersService(offers, actors);
        this.statsService = new GetOfferStatsService(offers, actors);
        this.getService = new GetOfferService(actors, support);
        this.eventsService = new ListOfferEventsService(offers, actors, support);
        this.createService = new CreateOfferService(offers, sellers, actors, support);
        this.updateService = new UpdateOfferService(offers, actors, support);
        this.transitionService = new TransitionOfferService(offers, actors, support);
    }

    public Page<OfferSummaryDto> search(OfferFilter filter, Pageable pageable) {
        return searchService.search(filter, pageable);
    }

    public OfferStatsDto stats(Long sellerId) {
        return statsService.stats(sellerId);
    }

    public OfferDetailDto get(long id) {
        return getService.get(id);
    }

    public List<OfferEventDto> events(long id) {
        return eventsService.events(id);
    }

    public OfferDetailDto create(SaveOfferRequest request) {
        return createService.create(request);
    }

    public OfferDetailDto update(long id, SaveOfferRequest request) {
        return updateService.update(id, request);
    }

    public OfferDetailDto transition(long id, OfferTransitionRequest request) {
        return transitionService.transition(id, request);
    }
}
