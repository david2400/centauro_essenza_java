package com.essenza.draco.modules.marketplace.application.service.offer;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.application.dto.OfferDtos.OfferDetailDto;
import com.essenza.draco.modules.marketplace.application.input.offer.GetOfferUseCase;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Detalle de la oferta con SKU del catálogo, desviación de precio y acciones permitidas. */
@Service
public class GetOfferService implements GetOfferUseCase {

    private final ActorProvider actors;
    private final OfferSupport support;

    public GetOfferService(ActorProvider actors, OfferSupport support) {
        this.actors = actors;
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public OfferDetailDto get(long id) {
        RequestActor actor = actors.current().requireAny(MarketplacePermissions.OFFERS_VIEW, MarketplacePermissions.OFFERS_MODERATE);
        return support.detail(actor, support.load(actor, id, false));
    }
}
