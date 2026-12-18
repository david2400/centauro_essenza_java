package com.essenza.draco.modules.marketplace.application.input.seller_account;

import java.time.LocalDate;

import com.essenza.draco.modules.marketplace.application.dto.BillingDtos.SellerAccountDto;

/** Estado de cuenta del vendedor: cargos, abonos, saldo, vencido e interés de mora. */
public interface GetSellerStatementUseCase {

    SellerAccountDto statement(long sellerId, LocalDate asOf);
}
