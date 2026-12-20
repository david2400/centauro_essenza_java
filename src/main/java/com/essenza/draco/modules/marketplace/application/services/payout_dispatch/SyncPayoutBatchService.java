package com.essenza.draco.modules.marketplace.application.services.payout_dispatch;

import org.springframework.stereotype.Service;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.domain.dto.PayoutDtos.BatchDetailDto;
import com.essenza.draco.modules.marketplace.application.input.payout.GetPayoutBatchUseCase;
import com.essenza.draco.modules.marketplace.application.input.payout_dispatch.SyncPayoutBatchUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.PayoutStore;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Consulta el resultado del lote en el proveedor (botón del lote). */
@Service
public class SyncPayoutBatchService implements SyncPayoutBatchUseCase {

    private final PayoutDispatchSupport support;
    private final PayoutStore store;
    private final ActorProvider actors;
    private final GetPayoutBatchUseCase getBatch;

    public SyncPayoutBatchService(PayoutDispatchSupport support, PayoutStore store, ActorProvider actors,
                                  GetPayoutBatchUseCase getBatch) {
        this.support = support;
        this.store = store;
        this.actors = actors;
        this.getBatch = getBatch;
    }

    @Override
    public BatchDetailDto sync(long batchId) {
        RequestActor actor = actors.current().require(MarketplacePermissions.BILLING_MANAGE);
        store.batch(actor.companyId(), batchId, false).orElseThrow(() -> PayoutDispatchSupport.notFound(batchId));
        support.syncBatch(actor.companyId(), batchId);
        return getBatch.get(batchId);
    }
}
