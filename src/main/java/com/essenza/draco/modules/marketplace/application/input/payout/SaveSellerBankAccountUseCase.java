package com.essenza.draco.modules.marketplace.application.input.payout;

import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.BankAccountDto;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.SaveBankAccountRequest;

/** Registra o reemplaza la cuenta bancaria de un vendedor. */
public interface SaveSellerBankAccountUseCase {

    BankAccountDto saveBankAccount(long sellerId, SaveBankAccountRequest request);
}
