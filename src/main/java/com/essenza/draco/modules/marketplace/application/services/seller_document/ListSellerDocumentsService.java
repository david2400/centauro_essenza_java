package com.essenza.draco.modules.marketplace.application.services.seller_document;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.domain.dto.SellerDtos.DocumentDto;
import com.essenza.draco.modules.marketplace.application.input.seller_document.ListSellerDocumentsUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerStore;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Documentos vigentes del vendedor; con indicador también los reemplazados. */
@Service
public class ListSellerDocumentsService implements ListSellerDocumentsUseCase {

    private final SellerStore sellers;
    private final ActorProvider actors;
    private final SellerDocumentSupport support;

    public ListSellerDocumentsService(SellerStore sellers, ActorProvider actors, SellerDocumentSupport support) {
        this.sellers = sellers;
        this.actors = actors;
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentDto> list(long sellerId, boolean includeSuperseded) {
        RequestActor actor = actors.current().require(MarketplacePermissions.SELLERS_VIEW);
        support.seller(actor, sellerId, false);
        return sellers.documents(actor.companyId(), sellerId, includeSuperseded).stream()
                .map(SellerDocumentSupport::toDto).toList();
    }
}
