package com.essenza.draco.modules.marketplace.application.services.offer;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.domain.dto.OfferDtos.CatalogSkuDto;
import com.essenza.draco.modules.marketplace.domain.dto.OfferDtos.OfferDetailDto;
import com.essenza.draco.modules.marketplace.domain.dto.OfferDtos.OfferSummaryDto;
import com.essenza.draco.modules.marketplace.domain.dto.OfferDtos.SaveOfferRequest;
import com.essenza.draco.modules.marketplace.application.output.repository.OfferStore;
import com.essenza.draco.modules.marketplace.application.output.repository.OfferStore.CatalogCopy;
import com.essenza.draco.modules.marketplace.application.output.repository.OfferStore.OfferRow;
import com.essenza.draco.modules.marketplace.application.input.consignment.FindConsignmentAvailableUseCase;
import com.essenza.draco.modules.marketplace.domain.MarketplaceRuleViolation;
import com.essenza.draco.modules.marketplace.domain.offer.OfferEnums.Action;
import com.essenza.draco.modules.marketplace.domain.offer.OfferEnums.Condition;
import com.essenza.draco.modules.marketplace.domain.offer.OfferEnums.Fulfillment;
import com.essenza.draco.modules.marketplace.domain.offer.OfferTerms;
import com.essenza.draco.modules.marketplace.domain.offer.OfferWorkflow;
import com.essenza.draco.modules.marketplace.domain.plan.PlanEnums;
import com.essenza.draco.shared.common.catalog.SkuPricing;
import com.essenza.draco.shared.common.catalog.SkuPricing.SkuSnapshot;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.exceptions.NotFoundException;
import com.essenza.draco.shared.security.RequestActor;

/**
 * Lógica compartida de ofertas: carga, copia del catálogo, condiciones, disponible de la
 * consignación y armado del detalle con acciones permitidas.
 */
@Component
public class OfferSupport {

    private final OfferStore offers;
    private final SkuPricing skus;
    private final Clock clock;
    private final String catalogCurrency;
    private final boolean fourEyes;
    private final FindConsignmentAvailableUseCase consignment;

    public OfferSupport(OfferStore offers, SkuPricing skus, Clock marketplaceClock,
                        @Value("${essenza.marketplace.catalog-currency:COP}") String catalogCurrency,
                        @Value("${essenza.marketplace.offers.four-eyes:false}") boolean fourEyes,
                        @Nullable FindConsignmentAvailableUseCase consignment) {
        this.offers = offers;
        this.skus = skus;
        this.clock = marketplaceClock;
        this.catalogCurrency = catalogCurrency;
        this.fourEyes = fourEyes;
        this.consignment = consignment;
    }

    public static String permissionFor(Action action) {
        return OfferWorkflow.moderation(action) ? MarketplacePermissions.OFFERS_MODERATE : MarketplacePermissions.OFFERS_MANAGE;
    }

    public OfferRow load(RequestActor actor, long id, boolean forUpdate) {
        return offers.find(actor.companyId(), id, forUpdate)
                .orElseThrow(() -> new NotFoundException("Oferta " + id + " no encontrada."));
    }

    public SkuSnapshot sku(long skuId) {
        return skus.resolve(null, skuId);
    }

    /** Datos vigentes del SKU; null si ya no existe en el catálogo. */
    public SkuSnapshot skuOrNull(long skuId) {
        try {
            return skus.resolve(null, skuId);
        } catch (NotFoundException ex) {
            return null;
        }
    }

    public CatalogCopy copyOrKeep(OfferRow row) {
        SkuSnapshot sku = skuOrNull(row.skuId());
        return sku == null ? row.catalog() : copy(sku);
    }

    public static CatalogCopy copy(SkuSnapshot sku) {
        String name = sku.name() == null ? null : sku.name().length() > 300 ? sku.name().substring(0, 300) : sku.name();
        return new CatalogCopy(sku.productId(), sku.code(), name);
    }

    public OfferTerms terms(SaveOfferRequest r, OfferTerms previous) {
        return OfferTerms.of(
                r.currency() == null || r.currency().isBlank() ? (previous != null ? previous.currency() : catalogCurrency) : r.currency(),
                r.price(),
                r.availableQuantity(),
                r.handlingDays(),
                r.condition() == null || r.condition().isBlank() ? null : PlanEnums.parse(Condition.class, r.condition(), "La condición"),
                r.fulfillment() == null || r.fulfillment().isBlank() ? null : PlanEnums.parse(Fulfillment.class, r.fulfillment(), "El despacho"),
                r.sellerSku());
    }

    /**
     * Despacho de la plataforma: el disponible no se escribe, sale de la consignación (saldo menos
     * lo reservado). Si la oferta ya despachaba desde la plataforma, conserva el disponible que
     * lleva la consignación.
     */
    public OfferTerms platformAvailable(RequestActor actor, long sellerId, long skuId, OfferTerms terms, OfferTerms previous) {
        if (terms.fulfillment() != Fulfillment.PLATFORM) {
            return terms;
        }
        if (previous != null && previous.fulfillment() == Fulfillment.PLATFORM) {
            return terms.withAvailableQuantity(previous.availableQuantity());
        }
        MarketplaceRuleViolation.check(consignment != null, "La consignación no está disponible en este entorno.");
        return terms.withAvailableQuantity(consignment.availableFor(actor.companyId(), sellerId, skuId));
    }

    public OfferDetailDto detail(RequestActor actor, OfferRow row) {
        SkuSnapshot sku = skuOrNull(row.skuId());
        boolean sellable = sku != null && sku.sellable();
        boolean sellerApproved = "APPROVED".equals(row.sellerStatus());
        BigDecimal deviation = sku == null ? null : row.terms().deviationFrom(sku.unitPrice(), catalogCurrency);
        boolean moderator = actor.has(MarketplacePermissions.OFFERS_MODERATE);
        boolean manager = actor.has(MarketplacePermissions.OFFERS_MANAGE);
        boolean creator = actor.userId().equals(row.createdBy());
        List<String> allowed = new ArrayList<>();
        for (Action action : OfferWorkflow.actionsFrom(row.status())) {
            boolean permitted = OfferWorkflow.moderation(action) ? moderator && !(fourEyes && creator) : manager;
            if (permitted) {
                allowed.add(action.name());
            }
        }
        List<String> editable = !manager ? List.of() : switch (row.status()) {
            case DRAFT, REJECTED -> List.of("price", "available_quantity", "handling_days", "condition", "seller_sku", "currency",
                    "fulfillment");
            case ACTIVE, PAUSED -> List.of("price", "available_quantity", "handling_days");
            default -> List.of();
        };
        if (row.terms().fulfillment() == Fulfillment.PLATFORM) {
            // El disponible lo lleva la consignación.
            editable = editable.stream().filter(field -> !"available_quantity".equals(field)).toList();
        }
        OfferTerms t = row.terms();
        return new OfferDetailDto(row.id(), row.sellerId(), row.sellerName(), row.sellerStatus(),
                sku == null ? new CatalogSkuDto(row.skuId(), row.catalog().productId(), row.catalog().skuCode(),
                        row.catalog().productName(), null, catalogCurrency, false)
                        : new CatalogSkuDto(row.skuId(), sku.productId(), sku.code(), sku.name(), sku.unitPrice(), catalogCurrency,
                        sku.sellable()),
                t.currency(), t.price(), t.availableQuantity(), t.handlingDays(), t.condition().name(), t.fulfillment().name(),
                t.sellerSku(), row.status().name(), row.statusReason(), row.statusChangedAt(), row.publishedAt(),
                OfferWorkflow.visible(row.status(), sellerApproved, sellable), deviation, OfferTerms.deviationAlert(deviation),
                allowed, editable, row.lockVersion(), row.createdAt(), row.createdBy(), row.updatedAt(), row.updatedBy());
    }

    public static OfferSummaryDto summary(OfferRow r) {
        OfferTerms t = r.terms();
        return new OfferSummaryDto(r.id(), r.sellerId(), r.sellerName(), r.sellerStatus(), r.skuId(), r.catalog().productId(),
                r.catalog().skuCode(), r.catalog().productName(), t.currency(), t.price(), t.availableQuantity(),
                t.handlingDays(), t.condition().name(), r.status().name(), r.publishedAt(), r.updatedAt());
    }

    /** "price: 89900 → 79900, available_quantity: 5 → 8" para la auditoría. */
    public static String describe(OfferTerms before, OfferTerms after, List<String> changed) {
        List<String> parts = new ArrayList<>();
        for (String field : changed) {
            String from;
            String to;
            switch (field) {
                case "price" -> { from = before.price().toPlainString(); to = after.price().toPlainString(); }
                case "available_quantity" -> { from = "" + before.availableQuantity(); to = "" + after.availableQuantity(); }
                case "handling_days" -> { from = "" + before.handlingDays(); to = "" + after.handlingDays(); }
                case "condition" -> { from = before.condition().name(); to = after.condition().name(); }
                case "currency" -> { from = before.currency(); to = after.currency(); }
                case "fulfillment" -> { from = before.fulfillment().name(); to = after.fulfillment().name(); }
                default -> { from = String.valueOf(before.sellerSku()); to = String.valueOf(after.sellerSku()); }
            }
            parts.add(field + ": " + from + " → " + to);
        }
        String text = String.join(", ", parts);
        return text.length() > 1000 ? text.substring(0, 1000) : text;
    }

    public static void checkLock(OfferRow row, Integer lockVersion) {
        MarketplaceRuleViolation.check(lockVersion != null, "Falta lock_version (concurrencia).");
        if (row.lockVersion() != lockVersion) {
            throw stale();
        }
    }

    public static ConflictException stale() {
        return new ConflictException("La oferta cambió mientras la editabas. Recarga e intenta de nuevo.");
    }

    public boolean fourEyes() {
        return fourEyes;
    }

    public Clock clock() {
        return clock;
    }
}
