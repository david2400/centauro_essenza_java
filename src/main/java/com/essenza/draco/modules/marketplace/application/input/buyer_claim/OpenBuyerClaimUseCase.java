package com.essenza.draco.modules.marketplace.application.input.buyer_claim;

import java.util.Optional;

import com.essenza.draco.shared.common.marketplace.BuyerClaims.Claim;

/** Abre el reclamo del comprador para un subpedido de vendedor externo (uno abierto a la vez). */
public interface OpenBuyerClaimUseCase {

    Claim open(long companyId, long orderId, String reason, String description);
}
