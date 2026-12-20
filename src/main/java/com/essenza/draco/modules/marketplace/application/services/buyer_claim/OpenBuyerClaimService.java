package com.essenza.draco.modules.marketplace.application.services.buyer_claim;

import com.essenza.draco.modules.marketplace.application.input.buyer_claim.OpenBuyerClaimUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.services.dispute.DisputeSupport;
import com.essenza.draco.modules.marketplace.domain.dispute.DisputeWorkflow;
import com.essenza.draco.shared.common.marketplace.BuyerClaims.Claim;

/** Abre el reclamo del comprador desde la tienda: el mismo flujo de disputas, registrado a su nombre. */
@Service
public class OpenBuyerClaimService implements OpenBuyerClaimUseCase {

    /** Actor con el que quedan registrados los reclamos que abre el comprador en la tienda en línea. */
    public static final String BUYER_ACTOR = "comprador";

    private final DisputeSupport support;

    public OpenBuyerClaimService(DisputeSupport support) {
        this.support = support;
    }

    @Transactional
    public Claim open(long companyId, long orderId, String reason, String description) {
        long id = support.openFor(companyId, orderId, reason, description, null, BUYER_ACTOR, "Comprador (tienda en línea)");
        return new Claim(DisputeWorkflow.number(id), DisputeWorkflow.Status.OPEN.name());
    }
}
