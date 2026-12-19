package com.essenza.draco.modules.marketplace.application.service.dispute;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.application.dto.DisputeDtos.DisputeDetailDto;
import com.essenza.draco.modules.marketplace.application.dto.DisputeDtos.OpenDisputeRequest;
import com.essenza.draco.modules.marketplace.application.input.dispute.OpenDisputeUseCase;
import com.essenza.draco.modules.marketplace.domain.MarketplaceRuleViolation;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Abre un reclamo del comprador contra un subpedido de vendedor externo (lo registra la tienda). */
@Service
@Transactional
public class OpenDisputeService implements OpenDisputeUseCase {

    private final DisputeSupport support;
    private final ActorProvider actors;

    public OpenDisputeService(DisputeSupport support, ActorProvider actors) {
        this.support = support;
        this.actors = actors;
    }

    @Override
    public DisputeDetailDto open(OpenDisputeRequest request) {
        RequestActor actor = actors.current().require(MarketplacePermissions.DISPUTES_MANAGE);
        MarketplaceRuleViolation.check(request != null && request.orderId() != null, "Indica la orden reclamada.");
        long id = support.openFor(actor.companyId(), request.orderId(), request.reason(), request.description(), request.claimedAmount(),
                actor.userId(), actor.displayName());
        return support.detail(actor, id);
    }
}
