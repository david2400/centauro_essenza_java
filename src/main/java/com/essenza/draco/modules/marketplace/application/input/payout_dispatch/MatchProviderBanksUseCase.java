package com.essenza.draco.modules.marketplace.application.input.payout_dispatch;

import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.BankMatchDto;

/** Liga por código o nombre las entidades del catálogo que aún no tienen id del proveedor. */
public interface MatchProviderBanksUseCase {

    BankMatchDto matchProviderBanks();
}
