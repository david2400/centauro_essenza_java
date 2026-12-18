package com.essenza.draco.modules.marketplace.application.input.payout;

import java.util.List;

import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.FormatDto;

/** Genérico + los formatos configurados (con includeInactive también los desactivados, solo GESTIONAR). */
public interface ListPayoutFormatsUseCase {

    List<FormatDto> formats(boolean includeInactive);
}
