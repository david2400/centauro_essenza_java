package com.essenza.draco.modules.marketplace.application.services.seller;

import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.domain.dto.SellerDtos.SaveSellerRequest;
import com.essenza.draco.modules.marketplace.domain.dto.SellerDtos.SellerDetailDto;
import com.essenza.draco.modules.marketplace.application.input.seller.UpdateSellerUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerStore;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerStore.SellerRow;
import com.essenza.draco.modules.marketplace.domain.MarketplaceRuleViolation;
import com.essenza.draco.modules.marketplace.domain.seller.SellerEnums.Status;
import com.essenza.draco.modules.marketplace.domain.seller.SellerProfile;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Reemplaza ficha y contactos con control de versión. No se edita en revisión ni cerrado. */
@Service
public class UpdateSellerService implements UpdateSellerUseCase {

    private final SellerStore sellers;
    private final ActorProvider actors;
    private final SellerSupport support;

    public UpdateSellerService(SellerStore sellers, ActorProvider actors, SellerSupport support) {
        this.sellers = sellers;
        this.actors = actors;
        this.support = support;
    }

    @Override
    @Transactional
    public SellerDetailDto update(long id, SaveSellerRequest request) {
        RequestActor actor = actors.current().require(MarketplacePermissions.SELLERS_MANAGE);
        SellerRow row = support.load(actor, id, true);
        SellerSupport.checkVersion(row, request.version());
        MarketplaceRuleViolation.check(row.status().profileEditable(), row.status() == Status.IN_REVIEW
                ? "El vendedor está en revisión: espera la decisión o pide correcciones antes de editar."
                : "Un vendedor cerrado no se edita.");
        SellerProfile profile = SellerSupport.profile(request, row.profile());
        MarketplaceRuleViolation.check(profile.kind() == row.profile().kind() || row.status() == Status.DRAFT,
                "El tipo de vendedor (propio o externo) solo se cambia en borrador.");
        Instant now = support.clock().instant();
        if (!sellers.updateProfile(actor.companyId(), id, row.version(), profile, actor.userId(), now)) {
            throw SellerSupport.stale();
        }
        sellers.addEvent(actor.companyId(), id, "EDITED", null, null, null, SellerSupport.changes(row.profile(), profile),
                actor.userId(), actor.displayName(), now);
        return support.detail(actor, support.load(actor, id, false));
    }
}
