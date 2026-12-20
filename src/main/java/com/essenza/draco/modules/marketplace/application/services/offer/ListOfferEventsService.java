package com.essenza.draco.modules.marketplace.application.services.offer;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.domain.dto.OfferDtos.OfferEventDto;
import com.essenza.draco.modules.marketplace.application.input.offer.ListOfferEventsUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.OfferStore;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Auditoría de la oferta: actor, fecha, acción, estados y motivo. */
@Service
public class ListOfferEventsService implements ListOfferEventsUseCase {

    private final OfferStore offers;
    private final ActorProvider actors;
    private final OfferSupport support;

    public ListOfferEventsService(OfferStore offers, ActorProvider actors, OfferSupport support) {
        this.offers = offers;
        this.actors = actors;
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public List<OfferEventDto> events(long id) {
        RequestActor actor = actors.current().requireAny(MarketplacePermissions.OFFERS_VIEW, MarketplacePermissions.OFFERS_MODERATE);
        support.load(actor, id, false);
        return offers.events(actor.companyId(), id, 300);
    }
}
