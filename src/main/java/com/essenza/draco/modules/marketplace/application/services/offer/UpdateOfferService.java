package com.essenza.draco.modules.marketplace.application.services.offer;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.domain.dto.OfferDtos.OfferDetailDto;
import com.essenza.draco.modules.marketplace.domain.dto.OfferDtos.SaveOfferRequest;
import com.essenza.draco.modules.marketplace.application.input.offer.UpdateOfferUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.OfferStore;
import com.essenza.draco.modules.marketplace.application.output.repository.OfferStore.CatalogCopy;
import com.essenza.draco.modules.marketplace.application.output.repository.OfferStore.OfferRow;
import com.essenza.draco.modules.marketplace.domain.offer.OfferTerms;
import com.essenza.draco.modules.marketplace.domain.offer.OfferWorkflow;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Edita las condiciones de la oferta con control de versión y auditoría de campos cambiados. */
@Service
public class UpdateOfferService implements UpdateOfferUseCase {

    private final OfferStore offers;
    private final ActorProvider actors;
    private final OfferSupport support;

    public UpdateOfferService(OfferStore offers, ActorProvider actors, OfferSupport support) {
        this.offers = offers;
        this.actors = actors;
        this.support = support;
    }

    @Override
    @Transactional
    public OfferDetailDto update(long id, SaveOfferRequest request) {
        RequestActor actor = actors.current().require(MarketplacePermissions.OFFERS_MANAGE);
        OfferRow row = support.load(actor, id, true);
        OfferSupport.checkLock(row, request.lockVersion());
        OfferTerms terms = support.platformAvailable(actor, row.sellerId(), row.skuId(), support.terms(request, row.terms()), row.terms());
        List<String> changed = OfferWorkflow.checkEdit(row.status(), row.terms(), terms);
        if (changed.isEmpty()) {
            return support.detail(actor, row);
        }
        Instant now = support.clock().instant();
        CatalogCopy catalog = support.copyOrKeep(row);
        if (!offers.updateTerms(actor.companyId(), id, row.lockVersion(), terms, catalog, actor.userId(), now)) {
            throw OfferSupport.stale();
        }
        offers.addEvent(actor.companyId(), id, "EDITED", null, null, null, OfferSupport.describe(row.terms(), terms, changed),
                actor.userId(), actor.displayName(), now);
        return support.detail(actor, support.load(actor, id, false));
    }
}
