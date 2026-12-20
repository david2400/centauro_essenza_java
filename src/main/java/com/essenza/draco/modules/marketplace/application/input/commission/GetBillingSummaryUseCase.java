package com.essenza.draco.modules.marketplace.application.input.commission;

import com.essenza.draco.modules.marketplace.domain.dto.BillingDtos.BillingSummaryDto;

/** Comisiones por estado y saldo por cobrar a vendedores. */
public interface GetBillingSummaryUseCase {

    BillingSummaryDto summary();
}
