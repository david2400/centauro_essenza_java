package com.essenza.draco.modules.marketplace.application.input.payout;

import java.util.List;

/** Qué le falta a cada pago pendiente del lote para la dispersión automática. */
public interface ListPayoutDispatchProblemsUseCase {

    List<String> dispatchProblems(long batchId);
}
