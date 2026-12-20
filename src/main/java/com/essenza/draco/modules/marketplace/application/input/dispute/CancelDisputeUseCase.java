package com.essenza.draco.modules.marketplace.application.input.dispute;

import com.essenza.draco.modules.marketplace.domain.dto.DisputeDtos.CancelRequest;
import com.essenza.draco.modules.marketplace.domain.dto.DisputeDtos.DisputeDetailDto;

/** Cancela el reclamo con motivo. */
public interface CancelDisputeUseCase {

    DisputeDetailDto cancel(long id, CancelRequest request);
}
