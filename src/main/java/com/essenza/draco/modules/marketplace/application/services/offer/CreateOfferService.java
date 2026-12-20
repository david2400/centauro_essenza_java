package com.essenza.draco.modules.marketplace.application.services.offer;

import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.domain.dto.OfferDtos.OfferDetailDto;
import com.essenza.draco.modules.marketplace.domain.dto.OfferDtos.SaveOfferRequest;
import com.essenza.draco.modules.marketplace.application.input.offer.CreateOfferUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.OfferStore;
import com.essenza.draco.modules.marketplace.application.output.repository.OfferStore.NewOffer;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerStore;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerStore.SellerRow;
import com.essenza.draco.modules.marketplace.domain.MarketplaceRuleViolation;
import com.essenza.draco.modules.marketplace.domain.offer.OfferEnums.Status;
import com.essenza.draco.modules.marketplace.domain.offer.OfferTerms;
import com.essenza.draco.modules.marketplace.domain.seller.SellerEnums.Kind;
import com.essenza.draco.shared.common.catalog.SkuPricing.SkuSnapshot;
import com.essenza.draco.shared.exceptions.NotFoundException;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/**
 * Crea una oferta de vendedor externo en borrador. El vendedor propio vende con el precio
 * del SKU y el inventario existentes, sin ofertas.
 */
@Service
public class CreateOfferService implements CreateOfferUseCase {

    private final OfferStore offers;
    private final SellerStore sellers;
    private final ActorProvider actors;
    private final OfferSupport support;

    public CreateOfferService(OfferStore offers, SellerStore sellers, ActorProvider actors, OfferSupport support) {
        this.offers = offers;
        this.sellers = sellers;
        this.actors = actors;
        this.support = support;
    }

    @Override
    @Transactional
    public OfferDetailDto create(SaveOfferRequest request) {
        RequestActor actor = actors.current().require(MarketplacePermissions.OFFERS_MANAGE);
        MarketplaceRuleViolation.check(request.sellerId() != null, "Elige el vendedor.");
        MarketplaceRuleViolation.check(request.skuId() != null, "Elige el SKU del catálogo.");
        // El vendedor se busca en la empresa del token: un id de otra empresa "no existe".
        SellerRow seller = sellers.find(actor.companyId(), request.sellerId(), true)
                .orElseThrow(() -> new NotFoundException("Vendedor " + request.sellerId() + " no encontrado."));
        MarketplaceRuleViolation.check(seller.profile().kind() == Kind.EXTERNAL,
                "El vendedor propio vende con el precio y el inventario del catálogo; las ofertas son de vendedores externos.");
        MarketplaceRuleViolation.check(!"CLOSED".equals(seller.status().name()), "Un vendedor cerrado no publica ofertas.");
        SkuSnapshot sku = support.sku(request.skuId());
        OfferTerms terms = support.platformAvailable(actor, seller.id(), request.skuId(), support.terms(request, null), null);
        Instant now = support.clock().instant();
        long id = offers.insert(actor.companyId(), new NewOffer(seller.id(), request.skuId(), OfferSupport.copy(sku), terms),
                actor.userId(), now);
        offers.addEvent(actor.companyId(), id, "CREATED", null, Status.DRAFT, null,
                sku.code() + " · " + terms.currency() + " " + terms.price().toPlainString(), actor.userId(), actor.displayName(), now);
        return support.detail(actor, support.load(actor, id, false));
    }
}
