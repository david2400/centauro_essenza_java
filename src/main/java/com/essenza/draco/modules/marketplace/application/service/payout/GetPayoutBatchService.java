package com.essenza.draco.modules.marketplace.application.service.payout;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.BatchDetailDto;
import com.essenza.draco.modules.marketplace.application.input.payout.GetPayoutBatchUseCase;

/** Detalle de un lote con sus pagos y acciones disponibles. */
@Service
public class GetPayoutBatchService implements GetPayoutBatchUseCase {

    private final PayoutSupport support;

    public GetPayoutBatchService(PayoutSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public BatchDetailDto get(long batchId) {
        return support.detail(support.view(), batchId);
    }
}
