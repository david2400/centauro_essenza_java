package com.essenza.draco.modules.marketplace.application.service.buyer_claim;

import org.springframework.stereotype.Service;

import com.essenza.draco.modules.marketplace.domain.dispute.DisputeWorkflow;

/** Indica si el estado de la orden admite un reclamo del comprador. */
@Service
public class CheckBuyerClaimableService {

    public boolean claimable(String orderState) {
        return DisputeWorkflow.disputable(orderState);
    }
}
