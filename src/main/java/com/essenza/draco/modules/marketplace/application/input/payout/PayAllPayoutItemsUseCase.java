package com.essenza.draco.modules.marketplace.application.input.payout;

import com.essenza.draco.modules.marketplace.domain.dto.PayoutDtos.BatchDetailDto;
import com.essenza.draco.modules.marketplace.domain.dto.PayoutDtos.PayRequest;

/** Registra el pago de todos los pendientes del lote con la misma referencia. */
public interface PayAllPayoutItemsUseCase {

    BatchDetailDto payAll(long batchId, PayRequest request);
}
