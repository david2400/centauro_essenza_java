package com.essenza.draco.modules.marketplace.application.input.dispute;

import com.essenza.draco.modules.marketplace.application.dto.DisputeDtos.DisputeDetailDto;
import com.essenza.draco.modules.marketplace.application.dto.DisputeDtos.RespondRequest;

/** Registra la respuesta del vendedor al reclamo. */
public interface RespondDisputeUseCase {

    DisputeDetailDto respond(long id, RespondRequest request);
}
