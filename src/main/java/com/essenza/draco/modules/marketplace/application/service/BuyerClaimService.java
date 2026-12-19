package com.essenza.draco.modules.marketplace.application.service;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.essenza.draco.modules.marketplace.application.service.buyer_claim.CheckBuyerClaimableService;
import com.essenza.draco.modules.marketplace.application.service.buyer_claim.FindLatestBuyerClaimService;
import com.essenza.draco.modules.marketplace.application.service.buyer_claim.OpenBuyerClaimService;
import com.essenza.draco.shared.common.marketplace.BuyerClaims;

/**
 * Fachada de los reclamos del comprador: implementa el SPI compartido {@link BuyerClaims} (lo consume
 * ventas desde la tienda) y delega cada operación en su servicio especializado.
 */
@Service
public class BuyerClaimService implements BuyerClaims {

    static final String BUYER_ACTOR = OpenBuyerClaimService.BUYER_ACTOR;

    private final CheckBuyerClaimableService claimableService;
    private final FindLatestBuyerClaimService latestService;
    private final OpenBuyerClaimService openService;

    @Autowired
    public BuyerClaimService(CheckBuyerClaimableService claimableService, FindLatestBuyerClaimService latestService,
                             OpenBuyerClaimService openService) {
        this.claimableService = claimableService;
        this.latestService = latestService;
        this.openService = openService;
    }

    @Override
    public boolean claimable(String orderState) {
        return claimableService.claimable(orderState);
    }

    @Override
    public Optional<Claim> latest(long companyId, long orderId) {
        return latestService.latest(companyId, orderId);
    }

    @Override
    public Claim open(long companyId, long orderId, String reason, String description) {
        return openService.open(companyId, orderId, reason, description);
    }
}
