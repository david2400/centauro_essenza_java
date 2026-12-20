package com.essenza.draco.modules.marketplace.application.input.payout;

import com.essenza.draco.modules.marketplace.domain.dto.PayoutDtos.FormatDto;
import com.essenza.draco.modules.marketplace.domain.dto.PayoutDtos.SaveFormatRequest;

/** Crea o edita un formato del archivo de pagos (id null = nuevo). */
public interface SavePayoutFormatUseCase {

    FormatDto saveFormat(Long id, SaveFormatRequest request);
}
