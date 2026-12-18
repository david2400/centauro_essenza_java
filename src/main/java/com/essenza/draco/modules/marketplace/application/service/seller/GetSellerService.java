package com.essenza.draco.modules.marketplace.application.service.seller;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.application.dto.SellerDtos.SellerDetailDto;
import com.essenza.draco.modules.marketplace.application.input.seller.GetSellerUseCase;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Ficha completa del vendedor: contactos, documentos, planes, readiness y acciones permitidas. */
@Service
public class GetSellerService implements GetSellerUseCase {

    private final ActorProvider actors;
    private final SellerSupport support;

    public GetSellerService(ActorProvider actors, SellerSupport support) {
        this.actors = actors;
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public SellerDetailDto get(long id) {
        RequestActor actor = actors.current().require(MarketplacePermissions.SELLERS_VIEW);
        return support.detail(actor, support.load(actor, id, false));
    }
}
