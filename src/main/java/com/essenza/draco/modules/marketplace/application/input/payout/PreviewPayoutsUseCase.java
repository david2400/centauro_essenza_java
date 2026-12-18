package com.essenza.draco.modules.marketplace.application.input.payout;

import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.PreviewDto;

/** Cuánto se liquidaría hoy a cada vendedor con saldo liberado. */
public interface PreviewPayoutsUseCase {

    PreviewDto preview();
}
