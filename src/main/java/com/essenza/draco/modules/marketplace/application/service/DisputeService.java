package com.essenza.draco.modules.marketplace.application.service;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.essenza.draco.modules.marketplace.application.dto.DisputeDtos.CancelRequest;
import com.essenza.draco.modules.marketplace.application.dto.DisputeDtos.DisputeDetailDto;
import com.essenza.draco.modules.marketplace.application.dto.DisputeDtos.DisputeStatsDto;
import com.essenza.draco.modules.marketplace.application.dto.DisputeDtos.DisputeSummaryDto;
import com.essenza.draco.modules.marketplace.application.dto.DisputeDtos.OpenDisputeRequest;
import com.essenza.draco.modules.marketplace.application.dto.DisputeDtos.OrderDisputeDto;
import com.essenza.draco.modules.marketplace.application.dto.DisputeDtos.ResolveRequest;
import com.essenza.draco.modules.marketplace.application.dto.DisputeDtos.RespondRequest;
import com.essenza.draco.modules.marketplace.application.port.DisputeStore;
import com.essenza.draco.modules.marketplace.application.port.SellerLedgerStore;
import com.essenza.draco.modules.marketplace.application.service.dispute.CancelDisputeService;
import com.essenza.draco.modules.marketplace.application.service.dispute.DisputeSupport;
import com.essenza.draco.modules.marketplace.application.service.dispute.FindOrderDisputeService;
import com.essenza.draco.modules.marketplace.application.service.dispute.GetDisputeService;
import com.essenza.draco.modules.marketplace.application.service.dispute.GetDisputeStatsService;
import com.essenza.draco.modules.marketplace.application.service.dispute.OpenDisputeService;
import com.essenza.draco.modules.marketplace.application.service.dispute.ResolveDisputeService;
import com.essenza.draco.modules.marketplace.application.service.dispute.RespondDisputeService;
import com.essenza.draco.modules.marketplace.application.service.dispute.SearchDisputesService;
import com.essenza.draco.shared.security.ActorProvider;

/**
 * Fachada de los reclamos del comprador: delega cada operación en su servicio especializado.
 * Los constructores crudos componen los servicios internamente para las pruebas de integración;
 * en producción Spring inyecta los servicios por operación, que llevan las anotaciones transaccionales.
 */
@Service
public class DisputeService {

    private final OpenDisputeService openService;
    private final RespondDisputeService respondService;
    private final ResolveDisputeService resolveService;
    private final CancelDisputeService cancelService;
    private final GetDisputeService getService;
    private final SearchDisputesService searchService;
    private final GetDisputeStatsService statsService;
    private final FindOrderDisputeService orderDisputeService;
    private final DisputeSupport support;

    @Autowired
    public DisputeService(OpenDisputeService openService, RespondDisputeService respondService, ResolveDisputeService resolveService,
                          CancelDisputeService cancelService, GetDisputeService getService, SearchDisputesService searchService,
                          GetDisputeStatsService statsService, FindOrderDisputeService orderDisputeService, DisputeSupport support) {
        this.openService = openService;
        this.respondService = respondService;
        this.resolveService = resolveService;
        this.cancelService = cancelService;
        this.getService = getService;
        this.searchService = searchService;
        this.statsService = statsService;
        this.orderDisputeService = orderDisputeService;
        this.support = support;
    }

    /** Para pruebas sin reversa de lo cobrado por la tienda. */
    public DisputeService(DisputeStore store, SellerLedgerStore ledger, ActorProvider actors, Clock marketplaceClock,
                          int responseDays) {
        this(store, ledger, actors, marketplaceClock, responseDays, null);
    }

    /** Constructor crudo para las pruebas de integración: compone los servicios sin transacciones. */
    public DisputeService(DisputeStore store, SellerLedgerStore ledger, ActorProvider actors, Clock marketplaceClock,
                          @Value("${essenza.marketplace.disputes.response-days:3}") int responseDays, SellerProceedsService proceeds) {
        this.support = new DisputeSupport(store, actors, marketplaceClock, responseDays);
        this.openService = new OpenDisputeService(support, actors);
        this.respondService = new RespondDisputeService(support, actors, marketplaceClock);
        this.resolveService = new ResolveDisputeService(support, actors, ledger, marketplaceClock, proceeds);
        this.cancelService = new CancelDisputeService(support, actors, marketplaceClock);
        this.getService = new GetDisputeService(support);
        this.searchService = new SearchDisputesService(support);
        this.statsService = new GetDisputeStatsService(support);
        this.orderDisputeService = new FindOrderDisputeService(support);
    }

    public DisputeDetailDto open(OpenDisputeRequest request) {
        return openService.open(request);
    }

    /** Abre el reclamo a nombre de quien lo registra; la usa el reclamo del comprador desde la tienda. @return id del reclamo */
    public long openFor(long companyId, long orderId, String reasonText, String description, BigDecimal claimedAmount,
                        String actorId, String actorName) {
        return support.openFor(companyId, orderId, reasonText, description, claimedAmount, actorId, actorName);
    }

    public DisputeDetailDto respond(long id, RespondRequest request) {
        return respondService.respond(id, request);
    }

    public DisputeDetailDto resolve(long id, ResolveRequest request) {
        return resolveService.resolve(id, request);
    }

    public DisputeDetailDto cancel(long id, CancelRequest request) {
        return cancelService.cancel(id, request);
    }

    public DisputeDetailDto get(long id) {
        return getService.get(id);
    }

    public Page<DisputeSummaryDto> search(String status, Long sellerId, String q, Pageable pageable) {
        return searchService.search(status, sellerId, q, pageable);
    }

    public DisputeStatsDto stats() {
        return statsService.stats();
    }

    public Optional<OrderDisputeDto> ofOrder(long orderId) {
        return orderDisputeService.ofOrder(orderId);
    }
}
