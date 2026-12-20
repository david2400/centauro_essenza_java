package com.essenza.draco.modules.marketplace.application.services.buyer_claim;

import java.util.Optional;

import org.springframework.stereotype.Component;

import com.essenza.draco.modules.marketplace.application.input.buyer_claim.CheckBuyerClaimableUseCase;
import com.essenza.draco.modules.marketplace.application.input.buyer_claim.FindLatestBuyerClaimUseCase;
import com.essenza.draco.modules.marketplace.application.input.buyer_claim.OpenBuyerClaimUseCase;
import com.essenza.draco.shared.common.marketplace.BuyerClaims;

/** Adaptador del contrato con la tienda: reclamos del comprador sobre subpedidos de vendedor externo. */
@Component
public class BuyerClaimsService implements BuyerClaims {

    private final CheckBuyerClaimableUseCase claimable;
    private final FindLatestBuyerClaimUseCase latest;
    private final OpenBuyerClaimUseCase open;

    public BuyerClaimsService(CheckBuyerClaimableUseCase claimable, FindLatestBuyerClaimUseCase latest,
                              OpenBuyerClaimUseCase open) {
        this.claimable = claimable;
        this.latest = latest;
        this.open = open;
    }

    @Override
    public boolean claimable(String orderState) {
        return claimable.claimable(orderState);
    }

    @Override
    public Optional<Claim> latest(long companyId, long orderId) {
        return latest.latest(companyId, orderId);
    }

    @Override
    public Claim open(long companyId, long orderId, String reason, String description) {
        return open.open(companyId, orderId, reason, description);
    }
}
