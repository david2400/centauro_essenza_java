package com.essenza.draco.modules.marketplace.application.input.commission;

import com.essenza.draco.modules.marketplace.domain.dto.BillingDtos.CommissionDto;

/** Recalcula una comisión en revisión con la vigencia del día del pago. */
public interface RecalculateCommissionUseCase {

    CommissionDto recalculate(long commissionId);
}
