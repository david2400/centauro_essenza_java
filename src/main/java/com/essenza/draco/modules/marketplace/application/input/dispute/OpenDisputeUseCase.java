package com.essenza.draco.modules.marketplace.application.input.dispute;

import com.essenza.draco.modules.marketplace.application.dto.DisputeDtos.DisputeDetailDto;
import com.essenza.draco.modules.marketplace.application.dto.DisputeDtos.OpenDisputeRequest;

/** Abre un reclamo del comprador contra un subpedido de vendedor externo. */
public interface OpenDisputeUseCase {

    DisputeDetailDto open(OpenDisputeRequest request);
}
