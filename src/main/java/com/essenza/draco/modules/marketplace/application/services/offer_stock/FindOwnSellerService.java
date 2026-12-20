package com.essenza.draco.modules.marketplace.application.services.offer_stock;

import com.essenza.draco.modules.marketplace.application.input.offer_stock.FindOwnSellerUseCase;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.output.repository.OfferSaleStore;
import com.essenza.draco.shared.common.marketplace.OfferStock.SellerRef;

/** El vendedor propio de la empresa (para distinguir ventas propias de las de terceros). */
@Service
@Transactional
public class FindOwnSellerService implements FindOwnSellerUseCase {

    private final OfferSaleStore store;

    public FindOwnSellerService(OfferSaleStore store) {
        this.store = store;
    }

    @Transactional(readOnly = true)
    public Optional<SellerRef> ownSeller(long companyId) {
        return store.ownSeller(companyId).map(seller -> new SellerRef(seller.id(), seller.name()));
    }
}
