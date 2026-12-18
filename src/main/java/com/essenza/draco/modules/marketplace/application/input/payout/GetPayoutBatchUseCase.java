package com.essenza.draco.modules.marketplace.application.input.payout;

import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.BatchDetailDto;

/** Detalle de un lote con sus pagos y acciones disponibles. */
public interface GetPayoutBatchUseCase {

    BatchDetailDto get(long batchId);
}
