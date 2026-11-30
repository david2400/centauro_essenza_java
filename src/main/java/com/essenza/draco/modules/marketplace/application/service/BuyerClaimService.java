package com.essenza.draco.modules.marketplace.application.service;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.port.DisputeStore;
import com.essenza.draco.modules.marketplace.domain.dispute.DisputeWorkflow;
import com.essenza.draco.shared.common.marketplace.BuyerClaims;

/** Reclamos del comprador desde la tienda: el mismo flujo de disputas, registrado a su nombre. */
@Service
public class BuyerClaimService implements BuyerClaims {

    static final String BUYER_ACTOR = "comprador";

    private final DisputeService disputes;
    private final DisputeStore store;

    public BuyerClaimService(DisputeService disputes, DisputeStore store) {
        this.disputes = disputes;
        this.store = store;
    }

    @Override
    public boolean claimable(String orderState) {
        return DisputeWorkflow.disputable(orderState);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Claim> latest(long companyId, long orderId) {
        return store.latestForOrder(companyId, orderId).map(d -> new Claim(d.number(), d.status()));
    }

    @Override
    @Transactional
    public Claim open(long companyId, long orderId, String reason, String description) {
        long id = disputes.openFor(companyId, orderId, reason, description, null, BUYER_ACTOR, "Comprador (tienda en línea)");
        return new Claim(DisputeWorkflow.number(id), DisputeWorkflow.Status.OPEN.name());
    }
}
