package com.essenza.draco.modules.marketplace.application.services.payout_dispatch;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.essenza.draco.modules.marketplace.application.input.payout_dispatch.SyncAllPayoutBatchesUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.PayoutStore;
import com.essenza.draco.modules.marketplace.application.output.repository.PayoutStore.BatchKey;

/** Sincronizador programado: todos los lotes en dispersión. Uno que falle no detiene los demás. */
@Service
public class SyncAllPayoutBatchesService implements SyncAllPayoutBatchesUseCase {

    private static final Logger log = LoggerFactory.getLogger(SyncAllPayoutBatchesService.class);

    private final PayoutDispatchSupport support;
    private final PayoutStore store;

    public SyncAllPayoutBatchesService(PayoutDispatchSupport support, PayoutStore store) {
        this.support = support;
        this.store = store;
    }

    @Override
    public int syncAll() {
        int done = 0;
        for (BatchKey key : store.sentBatches(support.dispatcher.provider())) {
            try {
                if (support.syncBatch(key.companyId(), key.batchId())) {
                    done++;
                }
            } catch (RuntimeException ex) {
                log.warn("No se pudo sincronizar el lote de pagos {}: {}", key.batchId(), ex.getMessage());
            }
        }
        return done;
    }
}
