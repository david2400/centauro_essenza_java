package com.essenza.draco.modules.marketplace.application.input.consignment;


/** Reintegra a consignación las unidades de una línea cancelada. */
public interface ReverseConsignmentSaleUseCase {

    void unsold(long offerId, long orderId, long lineId);
}
