package com.essenza.draco.modules.marketplace.application.input.offer_stock;

import com.essenza.draco.shared.common.marketplace.OfferStock.OfferQuote;

/** Bloquea la oferta para venderla dentro de la transacción de ventas. */
public interface LockOfferForSaleUseCase {

    OfferQuote lockForSale(long companyId, Long offerId);
}
