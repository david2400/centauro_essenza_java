package com.essenza.draco.modules.marketplace.application.input.offer_stock;

import java.util.Optional;

import com.essenza.draco.shared.common.marketplace.OfferStock.SellerRef;

/** El vendedor propio de la empresa (la tienda vendiendo como vendedor). */
public interface FindOwnSellerUseCase {

    Optional<SellerRef> ownSeller(long companyId);
}
