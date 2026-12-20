package com.essenza.draco.modules.marketplace.application.services.consignment;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.domain.dto.ConsignmentDtos.DocumentDto;
import com.essenza.draco.modules.marketplace.domain.dto.ConsignmentDtos.LineRequest;
import com.essenza.draco.modules.marketplace.application.output.repository.ConsignmentStore;
import com.essenza.draco.modules.marketplace.application.output.repository.ConsignmentStore.NewMovement;
import com.essenza.draco.modules.marketplace.application.output.repository.ConsignmentStore.OfferRef;
import com.essenza.draco.modules.marketplace.application.output.repository.ConsignmentStore.SellerRef;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerLedgerStore;
import com.essenza.draco.modules.marketplace.domain.MarketplaceRuleViolation;
import com.essenza.draco.modules.marketplace.domain.consignment.ConsignmentRules.Bin;
import com.essenza.draco.modules.marketplace.domain.consignment.ConsignmentRules.Line;
import com.essenza.draco.modules.marketplace.domain.consignment.ConsignmentRules.MovementKind;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.exceptions.NotFoundException;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/**
 * Lógica compartida de la consignación: recepción y devolución de mercancía, saldo bloqueado por
 * bodega, sincronización del disponible de la oferta de la plataforma y los abonos/reversos de lo
 * vendido (CONSIGNMENT_SALE / CONSIGNMENT_REVERSAL) con claves idempotentes.
 */
@Service
public class ConsignmentSupport {

    static final String SYSTEM = "sistema";

    final ConsignmentStore store;
    final ActorProvider actors;
    final Clock clock;
    final SellerLedgerStore ledger;

    public ConsignmentSupport(ConsignmentStore store, ActorProvider actors, Clock marketplaceClock, SellerLedgerStore ledger) {
        this.store = store;
        this.actors = actors;
        this.clock = marketplaceClock;
        this.ledger = ledger;
    }

    void receive(RequestActor actor, long sellerId, Line line, long warehouseId, long documentId, Instant now) {
        Bin bin = store.lockOrCreate(actor.companyId(), sellerId, line.skuId(), warehouseId, now);
        int balance = store.addToStock(bin.stockId(), line.quantity(), now);
        store.insertMovement(new NewMovement(actor.companyId(), bin.stockId(), sellerId, line.skuId(), warehouseId,
                MovementKind.RECEIPT.name(), line.quantity(), balance, documentId, null, null, null, null, actor.userId(), now));
        syncOffer(actor.companyId(), sellerId, line.skuId(), line.quantity(), now);
    }

    void giveBack(RequestActor actor, long sellerId, Line line, long warehouseId, String warehouse, String skuCode,
                  long documentId, Instant now) {
        Bin bin = bin(actor, sellerId, line, warehouseId, warehouse, skuCode);
        int balance = store.addToStock(bin.stockId(), -line.quantity(), now);
        store.insertMovement(new NewMovement(actor.companyId(), bin.stockId(), sellerId, line.skuId(), warehouseId,
                MovementKind.RETURN_TO_SELLER.name(), -line.quantity(), balance, documentId, null, null, null, null,
                actor.userId(), now));
        syncOffer(actor.companyId(), sellerId, line.skuId(), -line.quantity(), now);
    }

    /** Saldo de la bodega bloqueado, si alcanza para devolver al vendedor sin tocar lo reservado. */
    Bin bin(RequestActor actor, long sellerId, Line line, long warehouseId, String warehouse, String skuCode) {
        List<Bin> bins = store.lockBins(actor.companyId(), sellerId, line.skuId());
        Bin bin = bins.stream().filter(b -> b.warehouseId() == warehouseId).findFirst().orElse(null);
        int here = bin == null ? 0 : bin.onHand();
        MarketplaceRuleViolation.check(here >= line.quantity(), "En " + warehouse + " hay " + here + " unidades de " + skuCode
                + " del vendedor; no se pueden devolver " + line.quantity() + ".");
        int free = bins.stream().mapToInt(Bin::onHand).sum() - store.activeReserved(actor.companyId(), sellerId, line.skuId());
        MarketplaceRuleViolation.check(free >= line.quantity(), "De " + skuCode + " solo hay " + Math.max(0, free)
                + " unidades libres: las demás están reservadas en ventas pendientes de pago.");
        return bin;
    }

    /** El disponible de la oferta abierta con despacho de la plataforma sigue al saldo. */
    void syncOffer(long companyId, long sellerId, long skuId, int delta, Instant now) {
        store.lockOpenPlatformOffer(companyId, sellerId, skuId).ifPresent(offer -> {
            if (!store.adjustOfferAvailable(offer.id(), delta, now)) {
                throw new ConflictException("El disponible de la oferta " + offer.id() + " no cuadra con la consignación: "
                        + "revisa sus ventas pendientes antes de ajustar.");
            }
        });
    }

    static String saleKey(long lineId) {
        return "CSG-SALE:" + lineId;
    }

    /** Reversa lo abonado por la línea (todo o {@code quantity} unidades) si se abonó. */
    void reverseProceeds(OfferRef offer, long lineId, String key, Integer quantity, Instant now) {
        if (ledger == null || !store.ledgerKeyExists(offer.companyId(), saleKey(lineId))) {
            return;
        }
        store.lineSale(lineId).ifPresent(sale -> {
            java.math.BigDecimal amount = quantity == null || sale.quantity() <= 0 ? sale.total()
                    : sale.total().multiply(java.math.BigDecimal.valueOf(Math.min(quantity, sale.quantity())))
                            .divide(java.math.BigDecimal.valueOf(sale.quantity()), 2, java.math.RoundingMode.HALF_UP);
            postProceeds(offer, sale, key, "CONSIGNMENT_REVERSAL", amount, now);
        });
    }

    void postProceeds(OfferRef offer, ConsignmentStore.LineSale sale, String key, String type, java.math.BigDecimal amount,
                      Instant now) {
        if (ledger == null || amount.signum() == 0) {
            return;
        }
        java.time.LocalDate today = java.time.LocalDate.ofInstant(now, clock.getZone());
        ledger.post(offer.companyId(), new SellerLedgerStore.NewEntry(offer.sellerId(), type, amount, "COP", today, null,
                java.math.BigDecimal.ZERO, sale.orderNumber() != null ? sale.orderNumber() : "#" + sale.orderId(), null, null, key,
                null), SYSTEM, null, now);
    }

    RequestActor view() {
        return actors.current().requireAny(MarketplacePermissions.CONSIGNMENT_VIEW, MarketplacePermissions.CONSIGNMENT_MANAGE);
    }

    DocumentDto document(RequestActor actor, long id) {
        DocumentDto head = store.document(actor.companyId(), id)
                .orElseThrow(() -> new NotFoundException("No se encontró el documento de consignación " + id + "."));
        return new DocumentDto(head.id(), head.number(), head.kind(), head.sellerId(), head.sellerName(), head.warehouseId(),
                head.warehouseName(), head.reference(), head.notes(), head.units(), head.createdBy(), head.createdByName(),
                head.createdAt(), store.documentLines(actor.companyId(), id));
    }

    SellerRef seller(RequestActor actor, Long sellerId) {
        MarketplaceRuleViolation.check(sellerId != null, "Elige el vendedor.");
        SellerRef seller = store.seller(actor.companyId(), sellerId)
                .orElseThrow(() -> new NotFoundException("Vendedor " + sellerId + " no encontrado."));
        MarketplaceRuleViolation.check("EXTERNAL".equals(seller.kind()),
                "La consignación es para vendedores externos: la mercancía propia va en el inventario.");
        return seller;
    }

    String warehouse(Long warehouseId) {
        MarketplaceRuleViolation.check(warehouseId != null, "Elige la bodega.");
        return store.activeWarehouse(warehouseId)
                .orElseThrow(() -> new NotFoundException("La bodega " + warehouseId + " no existe o está inactiva."));
    }

    static List<Line> lines(List<LineRequest> requested) {
        if (requested == null) {
            return List.of();
        }
        List<Line> lines = new ArrayList<>();
        for (LineRequest line : requested) {
            MarketplaceRuleViolation.check(line != null && line.skuId() != null, "Cada línea necesita su SKU.");
            lines.add(new Line(line.skuId(), line.quantity() == null ? 0 : line.quantity()));
        }
        return lines;
    }

    static String clean(String value, int max) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String text = value.trim();
        return text.length() > max ? text.substring(0, max) : text;
    }
}
