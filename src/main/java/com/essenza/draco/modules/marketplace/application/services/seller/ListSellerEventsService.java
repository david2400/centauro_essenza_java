package com.essenza.draco.modules.marketplace.application.services.seller;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.domain.dto.SellerDtos.SellerEventDto;
import com.essenza.draco.modules.marketplace.application.input.seller.ListSellerEventsUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerStore;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Auditoría del vendedor: actor, fecha, acción, estados y motivo. */
@Service
public class ListSellerEventsService implements ListSellerEventsUseCase {

    private final SellerStore sellers;
    private final ActorProvider actors;
    private final SellerSupport support;

    public ListSellerEventsService(SellerStore sellers, ActorProvider actors, SellerSupport support) {
        this.sellers = sellers;
        this.actors = actors;
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SellerEventDto> events(long id) {
        RequestActor actor = actors.current().require(MarketplacePermissions.SELLERS_VIEW);
        support.load(actor, id, false);
        return sellers.events(actor.companyId(), id, 300);
    }
}
