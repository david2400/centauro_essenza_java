package com.essenza.draco.modules.marketplace.application.input.payout_dispatch;

import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.BatchDetailDto;

/** Envía los pagos pendientes del lote al proveedor de dispersión. */
public interface DispatchPayoutBatchUseCase {

    BatchDetailDto dispatch(long batchId);
}
