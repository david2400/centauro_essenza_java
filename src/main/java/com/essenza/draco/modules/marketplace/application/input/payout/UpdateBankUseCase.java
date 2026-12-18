package com.essenza.draco.modules.marketplace.application.input.payout;

import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.BankDto;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.SaveBankRequest;

/** Edita una entidad del catálogo. */
public interface UpdateBankUseCase {

    BankDto updateBank(long id, SaveBankRequest request);
}
