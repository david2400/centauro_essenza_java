package com.essenza.draco.modules.marketplace.application.input.buyer_claim;

import java.util.Optional;

import com.essenza.draco.shared.common.marketplace.BuyerClaims.Claim;

/** Si el estado del subpedido permite abrir un reclamo de comprador. */
public interface CheckBuyerClaimableUseCase {

    boolean claimable(String orderState);
}
