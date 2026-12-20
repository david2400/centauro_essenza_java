package com.essenza.draco.modules.marketplace.application.input.buyer_claim;

import java.util.Optional;

import com.essenza.draco.shared.common.marketplace.BuyerClaims.Claim;

/** El reclamo más reciente del comprador para un subpedido. */
public interface FindLatestBuyerClaimUseCase {

    Optional<Claim> latest(long companyId, long orderId);
}
