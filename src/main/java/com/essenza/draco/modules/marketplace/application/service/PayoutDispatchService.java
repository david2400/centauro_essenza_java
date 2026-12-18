package com.essenza.draco.modules.marketplace.application.service;

import java.time.Clock;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionOperations;
import org.springframework.transaction.support.TransactionTemplate;

import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.BankMatchDto;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.BatchDetailDto;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.ProviderBankDto;
import com.essenza.draco.modules.marketplace.application.input.payout.GetPayoutBatchUseCase;
import com.essenza.draco.modules.marketplace.application.input.payout.ListPayoutDispatchProblemsUseCase;
import com.essenza.draco.modules.marketplace.application.port.PayoutDispatcher;
import com.essenza.draco.modules.marketplace.application.port.PayoutStore;
import com.essenza.draco.modules.marketplace.application.port.SellerLedgerStore;
import com.essenza.draco.modules.marketplace.application.service.payout_dispatch.DispatchPayoutBatchService;
import com.essenza.draco.modules.marketplace.application.service.payout_dispatch.HandlePayoutProviderEventService;
import com.essenza.draco.modules.marketplace.application.service.payout_dispatch.ListProviderBanksService;
import com.essenza.draco.modules.marketplace.application.service.payout_dispatch.MatchProviderBanksService;
import com.essenza.draco.modules.marketplace.application.service.payout_dispatch.PayoutDispatchSupport;
import com.essenza.draco.modules.marketplace.application.service.payout_dispatch.SyncAllPayoutBatchesService;
import com.essenza.draco.modules.marketplace.application.service.payout_dispatch.SyncPayoutBatchService;
import com.essenza.draco.shared.security.ActorProvider;

/**
 * Fachada de la dispersión automática de liquidaciones: delega cada operación en su servicio
 * especializado. El constructor crudo compone los servicios internamente para las pruebas de
 * integración (adaptando la fachada de liquidaciones a los puertos que necesita); en producción
 * Spring inyecta los servicios por operación.
 */
@Service
public class PayoutDispatchService {

    private final DispatchPayoutBatchService dispatchService;
    private final SyncPayoutBatchService syncService;
    private final SyncAllPayoutBatchesService syncAllService;
    private final HandlePayoutProviderEventService providerEvents;
    private final ListProviderBanksService providerBanksService;
    private final MatchProviderBanksService matchService;

    @Autowired
    public PayoutDispatchService(DispatchPayoutBatchService dispatchService, SyncPayoutBatchService syncService,
                                 SyncAllPayoutBatchesService syncAllService, HandlePayoutProviderEventService providerEvents,
                                 ListProviderBanksService providerBanksService, MatchProviderBanksService matchService) {
        this.dispatchService = dispatchService;
        this.syncService = syncService;
        this.syncAllService = syncAllService;
        this.providerEvents = providerEvents;
        this.providerBanksService = providerBanksService;
        this.matchService = matchService;
    }

    public PayoutDispatchService(PayoutStore store, SellerLedgerStore ledger, PayoutService payouts, PayoutDispatcher dispatcher,
                                 ActorProvider actors, Clock marketplaceClock, PlatformTransactionManager transactions) {
        this(store, ledger, payouts, dispatcher, actors, marketplaceClock, new TransactionTemplate(transactions));
    }

    /** Constructor crudo para las pruebas de integración: compone los servicios sin transacciones. */
    public PayoutDispatchService(PayoutStore store, SellerLedgerStore ledger, PayoutService payouts, PayoutDispatcher dispatcher,
                                 ActorProvider actors, Clock marketplaceClock, TransactionOperations tx) {
        GetPayoutBatchUseCase getBatch = payouts::get;
        ListPayoutDispatchProblemsUseCase problems = payouts::dispatchProblems;
        PayoutDispatchSupport support = new PayoutDispatchSupport(store, ledger, dispatcher, marketplaceClock, tx, problems);
        this.dispatchService = new DispatchPayoutBatchService(support, store, actors, marketplaceClock, getBatch);
        this.syncService = new SyncPayoutBatchService(support, store, actors, getBatch);
        this.syncAllService = new SyncAllPayoutBatchesService(support, store);
        this.providerEvents = new HandlePayoutProviderEventService(support, store);
        this.providerBanksService = new ListProviderBanksService(support, store, actors);
        this.matchService = new MatchProviderBanksService(support, store, actors);
    }

    public BatchDetailDto dispatch(long batchId) {
        return dispatchService.dispatch(batchId);
    }

    public BatchDetailDto sync(long batchId) {
        return syncService.sync(batchId);
    }

    public int syncAll() {
        return syncAllService.syncAll();
    }

    public void onProviderEvent(List<String> candidateIds) {
        providerEvents.onProviderEvent(candidateIds);
    }

    public List<ProviderBankDto> providerBanks() {
        return providerBanksService.providerBanks();
    }

    public BankMatchDto matchProviderBanks() {
        return matchService.matchProviderBanks();
    }
}
