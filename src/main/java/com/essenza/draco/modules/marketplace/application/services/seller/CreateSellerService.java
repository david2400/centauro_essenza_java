package com.essenza.draco.modules.marketplace.application.services.seller;

import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.domain.dto.SellerDtos.SaveSellerRequest;
import com.essenza.draco.modules.marketplace.domain.dto.SellerDtos.SellerDetailDto;
import com.essenza.draco.modules.marketplace.application.input.seller.CreateSellerUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerStore;
import com.essenza.draco.modules.marketplace.domain.seller.SellerEnums.Status;
import com.essenza.draco.modules.marketplace.domain.seller.SellerProfile;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Crea un vendedor en borrador; sin código queda VEN-00001 y sin responsable queda quien lo crea. */
@Service
public class CreateSellerService implements CreateSellerUseCase {

    private final SellerStore sellers;
    private final ActorProvider actors;
    private final SellerSupport support;

    public CreateSellerService(SellerStore sellers, ActorProvider actors, SellerSupport support) {
        this.sellers = sellers;
        this.actors = actors;
        this.support = support;
    }

    @Override
    @Transactional
    public SellerDetailDto create(SaveSellerRequest request) {
        RequestActor actor = actors.current().require(MarketplacePermissions.SELLERS_MANAGE);
        SellerProfile profile = SellerSupport.profile(request, null);
        if (profile.accountManagerName() == null) {
            // Sin responsable explícito queda quien lo crea.
            profile = SellerSupport.withManager(profile, actor.userId(), actor.displayName());
        }
        Instant now = support.clock().instant();
        long id = sellers.insert(actor.companyId(), profile, Status.DRAFT, actor.userId(), now);
        if (profile.code() == null) {
            sellers.assignCode(actor.companyId(), id, String.format("VEN-%05d", id));
        }
        sellers.addEvent(actor.companyId(), id, "CREATED", null, Status.DRAFT, null, profile.kind().name(),
                actor.userId(), actor.displayName(), now);
        return support.detail(actor, support.load(actor, id, false));
    }
}
