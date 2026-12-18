package com.essenza.draco.modules.marketplace.application.service;

import java.time.Clock;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.essenza.draco.modules.marketplace.application.dto.OfferDtos.SellerOptionDto;
import com.essenza.draco.modules.marketplace.application.dto.SellerDtos.SaveSellerRequest;
import com.essenza.draco.modules.marketplace.application.dto.SellerDtos.SellerDetailDto;
import com.essenza.draco.modules.marketplace.application.dto.SellerDtos.SellerEventDto;
import com.essenza.draco.modules.marketplace.application.dto.SellerDtos.SellerStatsDto;
import com.essenza.draco.modules.marketplace.application.dto.SellerDtos.SellerSummaryDto;
import com.essenza.draco.modules.marketplace.application.dto.SellerDtos.SellerTransitionRequest;
import com.essenza.draco.modules.marketplace.application.port.AssignmentStore;
import com.essenza.draco.modules.marketplace.application.port.AssignmentStore.AssignmentRow;
import com.essenza.draco.modules.marketplace.application.port.SellerStore;
import com.essenza.draco.modules.marketplace.application.port.SellerStore.SellerFilter;
import com.essenza.draco.modules.marketplace.application.service.seller.CreateSellerService;
import com.essenza.draco.modules.marketplace.application.service.seller.GetSellerService;
import com.essenza.draco.modules.marketplace.application.service.seller.GetSellerStatsService;
import com.essenza.draco.modules.marketplace.application.service.seller.ListSellerEventsService;
import com.essenza.draco.modules.marketplace.application.service.seller.LookupSellersService;
import com.essenza.draco.modules.marketplace.application.service.seller.SearchSellersService;
import com.essenza.draco.modules.marketplace.application.service.seller.SellerSupport;
import com.essenza.draco.modules.marketplace.application.service.seller.TransitionSellerService;
import com.essenza.draco.modules.marketplace.application.service.seller.UpdateSellerService;
import com.essenza.draco.modules.marketplace.domain.assignment.PlanSchedule;
import com.essenza.draco.shared.security.ActorProvider;

/**
 * Vendedores: ficha, contactos, flujo de estados con motivo y auditoría. No hay borrado:
 * un vendedor se cierra y conserva su historial.
 *
 * <p>Fachada de compatibilidad para las pruebas de integración: compone los servicios por
 * operación de {@code service.seller}. En producción los controladores usan las interfaces
 * de {@code input.seller}.</p>
 */
public class SellerService {

    private final SearchSellersService searchService;
    private final LookupSellersService lookupService;
    private final GetSellerStatsService statsService;
    private final GetSellerService getService;
    private final ListSellerEventsService eventsService;
    private final CreateSellerService createService;
    private final UpdateSellerService updateService;
    private final TransitionSellerService transitionService;

    public SellerService(SellerStore sellers, AssignmentStore assignments, ActorProvider actors, Clock marketplaceClock) {
        SellerSupport support = new SellerSupport(sellers, assignments, marketplaceClock);
        this.searchService = new SearchSellersService(sellers, assignments, actors, support);
        this.lookupService = new LookupSellersService(sellers, actors);
        this.statsService = new GetSellerStatsService(sellers, actors);
        this.getService = new GetSellerService(actors, support);
        this.eventsService = new ListSellerEventsService(sellers, actors, support);
        this.createService = new CreateSellerService(sellers, actors, support);
        this.updateService = new UpdateSellerService(sellers, actors, support);
        this.transitionService = new TransitionSellerService(sellers, actors, support);
    }

    public Page<SellerSummaryDto> search(SellerFilter filter, Pageable pageable) {
        return searchService.search(filter, pageable);
    }

    /** Buscador de vendedores (formularios de ofertas). Excluye cerrados. */
    public List<SellerOptionDto> lookup(String q, String kind) {
        return lookupService.lookup(q, kind);
    }

    public SellerStatsDto stats() {
        return statsService.stats();
    }

    public SellerDetailDto get(long id) {
        return getService.get(id);
    }

    public List<SellerEventDto> events(long id) {
        return eventsService.events(id);
    }

    public SellerDetailDto create(SaveSellerRequest request) {
        return createService.create(request);
    }

    public SellerDetailDto update(long id, SaveSellerRequest request) {
        return updateService.update(id, request);
    }

    public SellerDetailDto transition(long id, SellerTransitionRequest request) {
        return transitionService.transition(id, request);
    }

    static PlanSchedule.Period period(AssignmentRow a) {
        return SellerSupport.period(a);
    }
}
