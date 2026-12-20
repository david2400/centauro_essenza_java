package com.essenza.draco.modules.marketplace.application.input.seller;

import com.essenza.draco.modules.marketplace.domain.dto.SellerDtos.SellerDetailDto;
import com.essenza.draco.modules.marketplace.domain.dto.SellerDtos.SellerTransitionRequest;

/** Cambia el estado del vendedor según el flujo (enviar, aprobar, suspender…). */
public interface TransitionSellerUseCase {

    SellerDetailDto transition(long id, SellerTransitionRequest request);
}
