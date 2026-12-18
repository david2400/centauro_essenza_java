package com.essenza.draco.modules.marketplace.application.input.payout;

import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.BankDto;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.SaveBankRequest;

/** Agrega una entidad al catálogo (banco, banco digital, billetera o cooperativa). */
public interface CreateBankUseCase {

    BankDto createBank(SaveBankRequest request);
}
