package com.essenza.draco.modules.marketplace.application.services.seller;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.domain.dto.SellerDtos.SellerStatsDto;
import com.essenza.draco.modules.marketplace.application.input.seller.GetSellerStatsUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerStore;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Totales de vendedores por estado y tipo. */
@Service
public class GetSellerStatsService implements GetSellerStatsUseCase {

    private final SellerStore sellers;
    private final ActorProvider actors;

    public GetSellerStatsService(SellerStore sellers, ActorProvider actors) {
        this.sellers = sellers;
        this.actors = actors;
    }

    @Override
    @Transactional(readOnly = true)
    public SellerStatsDto stats() {
        RequestActor actor = actors.current().require(MarketplacePermissions.SELLERS_VIEW);
        return sellers.stats(actor.companyId());
    }
}
