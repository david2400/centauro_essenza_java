package com.essenza.draco.modules.marketplace.application.input.dispute;

import com.essenza.draco.modules.marketplace.application.dto.DisputeDtos.DisputeDetailDto;

/** Detalle del reclamo con acciones disponibles y auditoría. */
public interface GetDisputeUseCase {

    DisputeDetailDto get(long id);
}
