package com.essenza.draco.modules.marketplace.application.input.payout_dispatch;

import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.BatchDetailDto;

/** Consulta el resultado del lote en el proveedor (botón del lote). */
public interface SyncPayoutBatchUseCase {

    BatchDetailDto sync(long batchId);
}
