package com.essenza.draco.modules.marketplace.application.input.payout_dispatch;

import java.util.List;

import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.ProviderBankDto;

/** Entidades del proveedor y cuál del catálogo está ligada a cada una. */
public interface ListProviderBanksUseCase {

    List<ProviderBankDto> providerBanks();
}
