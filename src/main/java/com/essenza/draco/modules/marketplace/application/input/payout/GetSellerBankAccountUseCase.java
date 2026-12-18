package com.essenza.draco.modules.marketplace.application.input.payout;

import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.BankAccountDto;

/** Cuenta bancaria de un vendedor (enmascarada sin COMISIONES.GESTIONAR). */
public interface GetSellerBankAccountUseCase {

    BankAccountDto bankAccount(long sellerId);
}
