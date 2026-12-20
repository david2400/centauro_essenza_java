package com.essenza.draco.modules.sales.application.input.cash;

import com.essenza.draco.modules.sales.domain.dto.cash.CashRegisterDto;
import com.essenza.draco.modules.sales.domain.dto.cash.SaveCashRegisterDto;

public interface UpdateCashRegisterUseCase {
    CashRegisterDto update(Long id, SaveCashRegisterDto input);
}
