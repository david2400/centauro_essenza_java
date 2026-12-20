package com.essenza.draco.modules.marketplace.application.input.dispute;

import com.essenza.draco.modules.marketplace.domain.dto.DisputeDtos.DisputeDetailDto;
import com.essenza.draco.modules.marketplace.domain.dto.DisputeDtos.ResolveRequest;

/** Decide el reclamo: reembolso o cambio, con el cargo al vendedor si aplica. */
public interface ResolveDisputeUseCase {

    DisputeDetailDto resolve(long id, ResolveRequest request);
}
