package com.essenza.draco.modules.marketplace.application.input.offer_stock;

import java.util.List;

import com.essenza.draco.shared.common.marketplace.OfferStock.OfferQuote;

/** Ofertas a la venta de un SKU en la empresa. */
public interface FindSaleOffersUseCase {

    List<OfferQuote> forSale(long companyId, Long skuId);
}
