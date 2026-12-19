package com.essenza.draco.modules.marketplace.application.input.dispute;

import java.util.Optional;

import com.essenza.draco.modules.marketplace.application.dto.DisputeDtos.OrderDisputeDto;

/** Último reclamo de una orden, si tiene. */
public interface FindOrderDisputeUseCase {

    Optional<OrderDisputeDto> ofOrder(long orderId);
}
