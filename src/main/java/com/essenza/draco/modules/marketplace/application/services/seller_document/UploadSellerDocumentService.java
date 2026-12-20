package com.essenza.draco.modules.marketplace.application.services.seller_document;

import java.time.Clock;
import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.domain.dto.SellerDtos.DocumentDto;
import com.essenza.draco.modules.marketplace.application.input.seller_document.UploadSellerDocumentUseCase;
import com.essenza.draco.modules.marketplace.application.output.storage.DocumentStorage;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerStore;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerStore.NewDocument;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerStore.SellerRow;
import com.essenza.draco.modules.marketplace.domain.MarketplaceRuleViolation;
import com.essenza.draco.modules.marketplace.domain.plan.PlanEnums;
import com.essenza.draco.modules.marketplace.domain.seller.SellerEnums.DocumentKind;
import com.essenza.draco.modules.marketplace.domain.seller.SellerEnums.Status;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/**
 * Sube un documento de soporte. Solo PDF, PNG y JPEG (se verifica el contenido, no la extensión),
 * máximo 10 MB. Reemplaza el vigente del mismo tipo y queda auditado.
 */
@Service
public class UploadSellerDocumentService implements UploadSellerDocumentUseCase {

    private final SellerStore sellers;
    private final DocumentStorage storage;
    private final ActorProvider actors;
    private final Clock clock;
    private final SellerDocumentSupport support;

    public UploadSellerDocumentService(SellerStore sellers, DocumentStorage storage, ActorProvider actors,
                                       Clock marketplaceClock, SellerDocumentSupport support) {
        this.sellers = sellers;
        this.storage = storage;
        this.actors = actors;
        this.clock = marketplaceClock;
        this.support = support;
    }

    @Override
    @Transactional
    public DocumentDto upload(long sellerId, String kindValue, String originalName, byte[] content) {
        RequestActor actor = actors.current().require(MarketplacePermissions.SELLERS_MANAGE);
        DocumentKind kind = PlanEnums.parse(DocumentKind.class, kindValue, "El tipo de documento");
        SellerRow seller = support.seller(actor, sellerId, true);
        MarketplaceRuleViolation.check(seller.status() != Status.CLOSED, "Un vendedor cerrado no recibe documentos.");
        MarketplaceRuleViolation.check(seller.status() != Status.IN_REVIEW,
                "El vendedor está en revisión: los documentos se cambian después de la decisión o al pedir correcciones.");
        MarketplaceRuleViolation.check(content != null && content.length > 0, "El archivo está vacío.");
        MarketplaceRuleViolation.check(content.length <= SellerDocumentSupport.MAX_BYTES, "El archivo supera 10 MB.");
        String contentType = SellerDocumentSupport.detectType(content);
        MarketplaceRuleViolation.check(contentType != null, "Solo se aceptan archivos PDF, PNG o JPG.");
        String fileName = SellerDocumentSupport.safeName(originalName, contentType);

        String key = storage.put(actor.companyId(), content);
        Instant now = clock.instant();
        long id = sellers.insertDocument(actor.companyId(), sellerId,
                new NewDocument(kind, fileName, contentType, content.length, SellerDocumentSupport.sha256(content), key),
                actor.userId(), now);
        if (kind != DocumentKind.OTRO) {
            sellers.supersedeDocuments(actor.companyId(), sellerId, kind, id, now);
        }
        sellers.addEvent(actor.companyId(), sellerId, "DOCUMENT_UPLOADED", null, null, null, kind + ": " + fileName,
                actor.userId(), actor.displayName(), now);
        return sellers.findDocument(actor.companyId(), sellerId, id).map(SellerDocumentSupport::toDto).orElseThrow();
    }
}
