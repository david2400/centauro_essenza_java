package com.essenza.draco.modules.marketplace.application.services.payout;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.input.payout.ListPayoutDispatchProblemsUseCase;

/** Qué le falta a cada pago pendiente del lote para la dispersión automática. */
@Service
public class ListPayoutDispatchProblemsService implements ListPayoutDispatchProblemsUseCase {

    private final PayoutSupport support;

    public ListPayoutDispatchProblemsService(PayoutSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> dispatchProblems(long batchId) {
        return support.problems(batchId);
    }
}
