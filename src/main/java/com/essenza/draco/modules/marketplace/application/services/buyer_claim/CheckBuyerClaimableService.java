package com.essenza.draco.modules.marketplace.application.services.buyer_claim;

import com.essenza.draco.modules.marketplace.application.input.buyer_claim.CheckBuyerClaimableUseCase;
import org.springframework.stereotype.Service;

import com.essenza.draco.modules.marketplace.domain.dispute.DisputeWorkflow;

/** Indica si el estado de la orden admite un reclamo del comprador. */
@Service
public class CheckBuyerClaimableService implements CheckBuyerClaimableUseCase {

    public boolean claimable(String orderState) {
        return DisputeWorkflow.disputable(orderState);
    }
}
