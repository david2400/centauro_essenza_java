package com.essenza.draco.modules.marketplace.application.services.buyer_claim;

import com.essenza.draco.modules.marketplace.application.input.buyer_claim.FindLatestBuyerClaimUseCase;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.output.repository.DisputeStore;
import com.essenza.draco.shared.common.marketplace.BuyerClaims.Claim;

/** Último reclamo del comprador de una orden, si tiene. */
@Service
public class FindLatestBuyerClaimService implements FindLatestBuyerClaimUseCase {

    private final DisputeStore store;

    public FindLatestBuyerClaimService(DisputeStore store) {
        this.store = store;
    }

    @Transactional(readOnly = true)
    public Optional<Claim> latest(long companyId, long orderId) {
        return store.latestForOrder(companyId, orderId).map(d -> new Claim(d.number(), d.status()));
    }
}
