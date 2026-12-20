package com.essenza.draco.modules.marketplace.application.input.payout;

import com.essenza.draco.modules.marketplace.domain.dto.PayoutDtos.BatchDetailDto;
import com.essenza.draco.modules.marketplace.domain.dto.PayoutDtos.PayRequest;

/** Registra el pago de un vendedor del lote (transferencia manual). */
public interface PayPayoutItemUseCase {

    BatchDetailDto pay(long batchId, long itemId, PayRequest request);
}
