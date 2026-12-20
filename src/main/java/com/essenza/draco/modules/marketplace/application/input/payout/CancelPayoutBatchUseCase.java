package com.essenza.draco.modules.marketplace.application.input.payout;

import com.essenza.draco.modules.marketplace.domain.dto.PayoutDtos.BatchDetailDto;
import com.essenza.draco.modules.marketplace.domain.dto.PayoutDtos.ReasonRequest;

/** Anula el lote completo (solo si no tiene pagos registrados). */
public interface CancelPayoutBatchUseCase {

    BatchDetailDto cancel(long batchId, ReasonRequest request);
}
