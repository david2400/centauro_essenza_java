package com.essenza.draco.modules.marketplace.application.services.seller_document;

import java.time.Clock;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.domain.dto.SellerDtos.DocumentFile;
import com.essenza.draco.modules.marketplace.application.input.seller_document.DownloadSellerDocumentUseCase;
import com.essenza.draco.modules.marketplace.application.output.storage.DocumentStorage;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerStore;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerStore.DocumentRow;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Abre el archivo privado para descargar; la descarga exige permiso y queda auditada. */
@Service
public class DownloadSellerDocumentService implements DownloadSellerDocumentUseCase {

    private final SellerStore sellers;
    private final DocumentStorage storage;
    private final ActorProvider actors;
    private final Clock clock;
    private final SellerDocumentSupport support;

    public DownloadSellerDocumentService(SellerStore sellers, DocumentStorage storage, ActorProvider actors,
                                         Clock marketplaceClock, SellerDocumentSupport support) {
        this.sellers = sellers;
        this.storage = storage;
        this.actors = actors;
        this.clock = marketplaceClock;
        this.support = support;
    }

    @Override
    @Transactional
    public DocumentFile download(long sellerId, long documentId) {
        RequestActor actor = actors.current().require(MarketplacePermissions.SELLERS_VIEW);
        support.seller(actor, sellerId, false);
        DocumentRow doc = support.document(actor, sellerId, documentId);
        sellers.addEvent(actor.companyId(), sellerId, "DOCUMENT_DOWNLOADED", null, null, null,
                doc.kind() + ": " + doc.fileName(), actor.userId(), actor.displayName(), clock.instant());
        return new DocumentFile(doc.fileName(), doc.contentType(), doc.sizeBytes(),
                storage.open(actor.companyId(), doc.storageKey()));
    }
}
