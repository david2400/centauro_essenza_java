package com.essenza.draco.modules.marketplace.application.input.consignment;


/** Descuenta de consignación las unidades vendidas de una oferta. */
public interface RecordConsignmentSaleUseCase {

    void sold(long offerId, long orderId, long lineId, int quantity);
}
