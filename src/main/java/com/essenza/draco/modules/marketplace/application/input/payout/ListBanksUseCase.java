package com.essenza.draco.modules.marketplace.application.input.payout;

import java.util.List;

import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.BankDto;

/** Entidades activas (para elegir); con includeInactive también las desactivadas (para administrarlas). */
public interface ListBanksUseCase {

    List<BankDto> banks(boolean includeInactive);
}
