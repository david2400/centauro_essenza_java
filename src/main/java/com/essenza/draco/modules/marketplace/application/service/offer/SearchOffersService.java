package com.essenza.draco.modules.marketplace.application.service.offer;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.application.dto.OfferDtos.OfferSummaryDto;
import com.essenza.draco.modules.marketplace.application.input.offer.SearchOffersUseCase;
import com.essenza.draco.modules.marketplace.application.port.OfferStore;
import com.essenza.draco.modules.marketplace.application.port.OfferStore.OfferFilter;
import com.essenza.draco.modules.marketplace.application.port.OfferStore.OfferRow;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Busca ofertas con paginado en servidor. */
@Service
public class SearchOffersService implements SearchOffersUseCase {

    private final OfferStore offers;
    private final ActorProvider actors;

    public SearchOffersService(OfferStore offers, ActorProvider actors) {
        this.offers = offers;
        this.actors = actors;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OfferSummaryDto> search(OfferFilter filter, Pageable pageable) {
        RequestActor actor = actors.current().requireAny(MarketplacePermissions.OFFERS_VIEW, MarketplacePermissions.OFFERS_MODERATE);
        Page<OfferRow> page = offers.search(actor.companyId(), filter, pageable);
        return new PageImpl<>(page.getContent().stream().map(OfferSupport::summary).toList(), pageable, page.getTotalElements());
    }
}
