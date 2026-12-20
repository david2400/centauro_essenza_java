package com.essenza.draco.modules.marketplace.application.input.seller_proceeds;


/** Abono pendiente al vendedor por una línea vendida de su oferta. */
public interface RecordProceedsSaleUseCase {

    void sold(long offerId, long lineId);
}
