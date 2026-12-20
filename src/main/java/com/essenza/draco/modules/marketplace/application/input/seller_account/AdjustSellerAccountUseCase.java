package com.essenza.draco.modules.marketplace.application.input.seller_account;

import com.essenza.draco.modules.marketplace.domain.dto.BillingDtos.AdjustmentRequest;
import com.essenza.draco.modules.marketplace.domain.dto.BillingDtos.SellerAccountDto;

/** Ajuste manual con motivo: positivo suma a la deuda, negativo la reduce. */
public interface AdjustSellerAccountUseCase {

    SellerAccountDto adjust(long sellerId, AdjustmentRequest request);
}
