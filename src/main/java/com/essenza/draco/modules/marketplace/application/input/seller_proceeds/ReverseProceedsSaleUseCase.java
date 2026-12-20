package com.essenza.draco.modules.marketplace.application.input.seller_proceeds;


/** Reversa el abono pendiente de una línea cancelada. */
public interface ReverseProceedsSaleUseCase {

    void unsold(long offerId, long lineId);
}
