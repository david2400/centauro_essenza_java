package com.essenza.draco.modules.marketplace.application.services.seller_document;

import java.time.Clock;
import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.domain.dto.SellerDtos.DocumentDto;
import com.essenza.draco.modules.marketplace.domain.dto.SellerDtos.ReviewDocumentRequest;
import com.essenza.draco.modules.marketplace.application.input.seller_document.ReviewSellerDocumentUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerStore;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerStore.DocumentRow;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerStore.SellerRow;
import com.essenza.draco.modules.marketplace.domain.MarketplaceRuleViolation;
import com.essenza.draco.modules.marketplace.domain.plan.PlanEnums;
import com.essenza.draco.modules.marketplace.domain.seller.SellerEnums.DocumentReview;
import com.essenza.draco.modules.marketplace.domain.seller.SellerEnums.Status;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Acepta o rechaza el documento vigente; al rechazar exige el motivo y queda auditado. */
@Service
public class ReviewSellerDocumentService implements ReviewSellerDocumentUseCase {

    private final SellerStore sellers;
    private final ActorProvider actors;
    private final Clock clock;
    private final SellerDocumentSupport support;

    public ReviewSellerDocumentService(SellerStore sellers, ActorProvider actors, Clock marketplaceClock,
                                       SellerDocumentSupport support) {
        this.sellers = sellers;
        this.actors = actors;
        this.clock = marketplaceClock;
        this.support = support;
    }

    @Override
    @Transactional
    public DocumentDto review(long sellerId, long documentId, ReviewDocumentRequest request) {
        RequestActor actor = actors.current().require(MarketplacePermissions.SELLERS_APPROVE);
        SellerRow seller = support.seller(actor, sellerId, true);
        MarketplaceRuleViolation.check(seller.status() != Status.CLOSED, "Un vendedor cerrado no se revisa.");
        DocumentRow doc = support.document(actor, sellerId, documentId);
        MarketplaceRuleViolation.check(doc.supersededAt() == null, "Este documento fue reemplazado; revisa el más reciente.");
        DocumentReview review = PlanEnums.parse(DocumentReview.class, request.status(), "La revisión");
        MarketplaceRuleViolation.check(review != DocumentReview.PENDING, "La revisión debe ser ACCEPTED o REJECTED.");
        String note = request.note() == null || request.note().isBlank() ? null : request.note().trim();
        MarketplaceRuleViolation.check(review != DocumentReview.REJECTED || (note != null && note.length() >= 5),
                "Explica por qué se rechaza (mínimo 5 caracteres).");
        MarketplaceRuleViolation.check(note == null || note.length() <= 1000, "La nota admite máximo 1000 caracteres.");
        Instant now = clock.instant();
        sellers.reviewDocument(actor.companyId(), documentId, review, note, actor.userId(), now);
        sellers.addEvent(actor.companyId(), sellerId, "DOCUMENT_" + review.name(), null, null, note,
                doc.kind() + ": " + doc.fileName(), actor.userId(), actor.displayName(), now);
        return sellers.findDocument(actor.companyId(), sellerId, documentId).map(SellerDocumentSupport::toDto).orElseThrow();
    }
}
