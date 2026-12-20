package com.essenza.draco.modules.marketplace.application.services.payout_dispatch;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.essenza.draco.modules.marketplace.application.input.payout_dispatch.HandlePayoutProviderEventUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.PayoutStore;
import com.essenza.draco.modules.marketplace.application.output.repository.PayoutStore.BatchKey;

/** Aviso del proveedor: solo dispara la consulta del lote al que se refiere (si existe); nunca se confía en su contenido. */
@Service
public class HandlePayoutProviderEventService implements HandlePayoutProviderEventUseCase {

    private final PayoutDispatchSupport support;
    private final PayoutStore store;

    public HandlePayoutProviderEventService(PayoutDispatchSupport support, PayoutStore store) {
        this.support = support;
        this.store = store;
    }

    @Override
    public void onProviderEvent(List<String> candidateIds) {
        for (String id : candidateIds) {
            if (id == null || id.isBlank() || id.length() > 64) {
                continue;
            }
            Optional<BatchKey> key = store.batchByProvider(support.dispatcher.provider(), id.trim());
            if (key.isPresent()) {
                support.syncBatch(key.get().companyId(), key.get().batchId());
                return;
            }
        }
    }
}
