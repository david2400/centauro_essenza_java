package com.essenza.draco.modules.marketplace.application.input.commission;

import com.essenza.draco.modules.marketplace.application.dto.BillingDtos.AccrualRunDto;

/** Devenga ya las comisiones exigibles de la empresa del usuario. */
public interface AccrueDueCommissionsUseCase {

    AccrualRunDto accrueDueNow();
}
