package com.essenza.draco.modules.marketplace.application.services.offer;

import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.domain.dto.OfferDtos.OfferStatsDto;
import com.essenza.draco.modules.marketplace.application.input.offer.GetOfferStatsUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.OfferStore;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Totales de ofertas por estado, opcionalmente de un vendedor. */
@Service
public class GetOfferStatsService implements GetOfferStatsUseCase {

    private final OfferStore offers;
    private final ActorProvider actors;

    public GetOfferStatsService(OfferStore offers, ActorProvider actors) {
        this.offers = offers;
        this.actors = actors;
    }

    @Override
    @Transactional(readOnly = true)
    public OfferStatsDto stats(Long sellerId) {
        RequestActor actor = actors.current().requireAny(MarketplacePermissions.OFFERS_VIEW, MarketplacePermissions.OFFERS_MODERATE);
        Map<String, Long> counts = offers.countByStatus(actor.companyId(), sellerId);
        long total = counts.values().stream().mapToLong(Long::longValue).sum();
        return new OfferStatsDto(total, counts.getOrDefault("DRAFT", 0L), counts.getOrDefault("PENDING_REVIEW", 0L),
                counts.getOrDefault("ACTIVE", 0L), counts.getOrDefault("REJECTED", 0L), counts.getOrDefault("PAUSED", 0L),
                counts.getOrDefault("CLOSED", 0L));
    }
}
