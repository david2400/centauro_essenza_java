package com.essenza.draco.modules.marketplace.application.services.consignment;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.domain.dto.ConsignmentDtos.DocumentDto;
import com.essenza.draco.modules.marketplace.domain.dto.ConsignmentDtos.SaveDocumentRequest;
import com.essenza.draco.modules.marketplace.application.input.consignment.SaveConsignmentDocumentUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.ConsignmentStore.SellerRef;
import com.essenza.draco.modules.marketplace.domain.MarketplaceRuleViolation;
import com.essenza.draco.modules.marketplace.domain.consignment.ConsignmentRules;
import com.essenza.draco.modules.marketplace.domain.consignment.ConsignmentRules.DocumentKind;
import com.essenza.draco.modules.marketplace.domain.consignment.ConsignmentRules.Line;
import com.essenza.draco.shared.exceptions.NotFoundException;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Recepción de mercancía del vendedor o devolución al vendedor, todo o nada. */
@Service
@Transactional
public class SaveConsignmentDocumentService implements SaveConsignmentDocumentUseCase {

    private final ConsignmentSupport support;
    private final ActorProvider actors;
    private final Clock clock;

    public SaveConsignmentDocumentService(ConsignmentSupport support, ActorProvider actors, Clock marketplaceClock) {
        this.support = support;
        this.actors = actors;
        this.clock = marketplaceClock;
    }

    @Override
    public DocumentDto saveDocument(SaveDocumentRequest request) {
        RequestActor actor = actors.current().require(MarketplacePermissions.CONSIGNMENT_MANAGE);
        MarketplaceRuleViolation.check(request != null, "Faltan los datos del documento.");
        DocumentKind kind = DocumentKind.parse(request.kind());
        MarketplaceRuleViolation.check(kind != DocumentKind.ADJUSTMENT, "Los ajustes se registran con el conteo de un SKU.");
        SellerRef seller = support.seller(actor, request.sellerId());
        MarketplaceRuleViolation.check(kind != DocumentKind.RECEIPT || !"CLOSED".equals(seller.status()),
                "El vendedor " + seller.name() + " está cerrado: no se le recibe mercancía.");
        String warehouse = support.warehouse(request.warehouseId());
        List<Line> lines = ConsignmentRules.checkLines(ConsignmentSupport.lines(request.lines()));
        Map<Long, String> codes = support.store.skuCodes(lines.stream().map(Line::skuId).toList());
        for (Line line : lines) {
            if (!codes.containsKey(line.skuId())) {
                throw new NotFoundException("No se encontró el SKU " + line.skuId() + ".");
            }
        }
        Instant now = clock.instant();
        // Orden fijo de bloqueo (por SKU) para no cruzarse con otra transacción.
        List<Line> ordered = new ArrayList<>(lines);
        ordered.sort(Comparator.comparingLong(Line::skuId));
        if (kind == DocumentKind.RETURN_TO_SELLER) {
            // Se valida todo antes de numerar el documento: o sale completo o no sale.
            for (Line line : ordered) {
                support.bin(actor, seller.id(), line, request.warehouseId(), warehouse, codes.get(line.skuId()));
            }
        }
        int units = lines.stream().mapToInt(Line::quantity).sum();
        long documentId = support.store.insertDocument(actor.companyId(), kind.name(), seller.id(), request.warehouseId(),
                ConsignmentSupport.clean(request.reference(), 80), ConsignmentSupport.clean(request.notes(), 500), units,
                actor.userId(), actor.displayName(), now);
        support.store.setDocumentNumber(documentId, ConsignmentRules.number(documentId));
        for (Line line : ordered) {
            if (kind == DocumentKind.RECEIPT) {
                support.receive(actor, seller.id(), line, request.warehouseId(), documentId, now);
            } else {
                support.giveBack(actor, seller.id(), line, request.warehouseId(), warehouse, codes.get(line.skuId()), documentId, now);
            }
        }
        return support.document(actor, documentId);
    }
}
