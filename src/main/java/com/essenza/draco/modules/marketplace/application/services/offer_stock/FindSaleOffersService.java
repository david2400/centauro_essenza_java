package com.essenza.draco.modules.marketplace.application.services.offer_stock;

import com.essenza.draco.modules.marketplace.application.input.offer_stock.FindSaleOffersUseCase;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.output.repository.OfferSaleStore;
import com.essenza.draco.shared.common.marketplace.OfferStock.OfferQuote;

/** Ofertas activas de un SKU para que ventas elija la mejor. */
@Service
@Transactional
public class FindSaleOffersService implements FindSaleOffersUseCase {

    private final OfferSaleStore store;

    public FindSaleOffersService(OfferSaleStore store) {
        this.store = store;
    }

    @Transactional(readOnly = true)
    public List<OfferQuote> forSale(long companyId, Long skuId) {
        return skuId == null ? List.of() : store.forSale(companyId, skuId).stream().map(OfferStockSupport::quote).toList();
    }
}
