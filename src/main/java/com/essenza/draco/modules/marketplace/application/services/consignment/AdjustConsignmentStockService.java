package com.essenza.draco.modules.marketplace.application.services.consignment;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.domain.dto.ConsignmentDtos.AdjustmentRequest;
import com.essenza.draco.modules.marketplace.domain.dto.ConsignmentDtos.DocumentDto;
import com.essenza.draco.modules.marketplace.application.input.consignment.AdjustConsignmentStockUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.ConsignmentStore.NewMovement;
import com.essenza.draco.modules.marketplace.application.output.repository.ConsignmentStore.SellerRef;
import com.essenza.draco.modules.marketplace.domain.MarketplaceRuleViolation;
import com.essenza.draco.modules.marketplace.domain.consignment.ConsignmentRules;
import com.essenza.draco.modules.marketplace.domain.consignment.ConsignmentRules.Bin;
import com.essenza.draco.modules.marketplace.domain.consignment.ConsignmentRules.DocumentKind;
import com.essenza.draco.modules.marketplace.domain.consignment.ConsignmentRules.MovementKind;
import com.essenza.draco.shared.exceptions.NotFoundException;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Conteo físico: deja el saldo del SKU en la bodega en lo contado (documento ADJUSTMENT). */
@Service
@Transactional
public class AdjustConsignmentStockService implements AdjustConsignmentStockUseCase {

    private final ConsignmentSupport support;
    private final ActorProvider actors;
    private final Clock clock;

    public AdjustConsignmentStockService(ConsignmentSupport support, ActorProvider actors, Clock marketplaceClock) {
        this.support = support;
        this.actors = actors;
        this.clock = marketplaceClock;
    }

    @Override
    public DocumentDto adjust(AdjustmentRequest request) {
        RequestActor actor = actors.current().require(MarketplacePermissions.CONSIGNMENT_MANAGE);
        MarketplaceRuleViolation.check(request != null && request.skuId() != null && request.countedQuantity() != null,
                "Indica el SKU y la cantidad contada.");
        SellerRef seller = support.seller(actor, request.sellerId());
        support.warehouse(request.warehouseId());
        if (support.store.skuCodes(List.of(request.skuId())).isEmpty()) {
            throw new NotFoundException("No se encontró el SKU " + request.skuId() + ".");
        }
        Instant now = clock.instant();
        support.store.lockBins(actor.companyId(), seller.id(), request.skuId()); // mismo orden de bloqueo que las ventas
        Bin bin = support.store.lockOrCreate(actor.companyId(), seller.id(), request.skuId(), request.warehouseId(), now);
        int total = support.store.lockBins(actor.companyId(), seller.id(), request.skuId()).stream().mapToInt(Bin::onHand).sum();
        int reserved = support.store.activeReserved(actor.companyId(), seller.id(), request.skuId());
        // Lo reservado que no cabe en las demás bodegas tiene que quedarse en esta.
        int mustStay = Math.max(0, reserved - (total - bin.onHand()));
        int delta = ConsignmentRules.adjustment(bin.onHand(), request.countedQuantity(), mustStay, request.reason());
        String reason = ConsignmentSupport.clean(request.reason(), 500);
        long documentId = support.store.insertDocument(actor.companyId(), DocumentKind.ADJUSTMENT.name(), seller.id(),
                request.warehouseId(), null, reason, Math.abs(delta), actor.userId(), actor.displayName(), now);
        support.store.setDocumentNumber(documentId, ConsignmentRules.number(documentId));
        int balance = support.store.addToStock(bin.stockId(), delta, now);
        support.store.insertMovement(new NewMovement(actor.companyId(), bin.stockId(), seller.id(), request.skuId(),
                request.warehouseId(), MovementKind.ADJUSTMENT.name(), delta, balance, documentId, null, null, null, reason,
                actor.userId(), now));
        support.syncOffer(actor.companyId(), seller.id(), request.skuId(), delta, now);
        return support.document(actor, documentId);
    }
}
