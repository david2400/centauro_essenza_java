package com.essenza.draco.modules.marketplace.application.input.payout;

import com.essenza.draco.modules.marketplace.domain.dto.PayoutDtos.BatchDetailDto;
import com.essenza.draco.modules.marketplace.domain.dto.PayoutDtos.ReasonRequest;

/** Saca un pago del lote: el saldo queda para una liquidación posterior. */
public interface RejectPayoutItemUseCase {

    BatchDetailDto reject(long batchId, long itemId, ReasonRequest request);
}
