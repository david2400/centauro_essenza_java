package com.essenza.draco.modules.marketplace.application.services.seller;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.domain.dto.OfferDtos.SellerOptionDto;
import com.essenza.draco.modules.marketplace.application.input.seller.LookupSellersUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerStore;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Buscador de vendedores (formularios de ofertas). Excluye cerrados. */
@Service
public class LookupSellersService implements LookupSellersUseCase {

    private final SellerStore sellers;
    private final ActorProvider actors;

    public LookupSellersService(SellerStore sellers, ActorProvider actors) {
        this.sellers = sellers;
        this.actors = actors;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SellerOptionDto> lookup(String q, String kind) {
        RequestActor actor = actors.current().requireAny(MarketplacePermissions.SELLERS_VIEW, MarketplacePermissions.OFFERS_MANAGE);
        return sellers.lookup(actor.companyId(), q, kind, 20).stream()
                .map(r -> new SellerOptionDto(r.id(),
                        r.profile().code(), r.profile().tradeName() != null ? r.profile().tradeName() : r.profile().legalName(),
                        r.profile().kind().name(), r.status().name()))
                .toList();
    }
}
