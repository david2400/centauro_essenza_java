package com.essenza.draco.modules.marketplace.application.input.seller_account;

import com.essenza.draco.modules.marketplace.application.dto.BillingDtos.FeeRunDto;

/** Genera las mensualidades del ciclo para los vendedores externos. Repetir no duplica. */
public interface GenerateSellerFeesUseCase {

    FeeRunDto generateFees(String cycleText);
}
