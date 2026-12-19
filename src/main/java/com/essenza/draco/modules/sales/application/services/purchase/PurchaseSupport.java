package com.essenza.draco.modules.sales.application.services.purchase;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.essenza.draco.modules.sales.application.dto.order.SaveOrderDetailsDto;
import com.essenza.draco.modules.sales.application.dto.purchase.PurchaseDtos.PurchaseDetailDto;
import com.essenza.draco.modules.sales.application.dto.purchase.PurchaseDtos.PurchaseSummaryDto;
import com.essenza.draco.modules.sales.application.dto.purchase.PurchaseDtos.SubOrderDto;
import com.essenza.draco.modules.sales.application.input.order.CreateFullOrderUseCase;
import com.essenza.draco.modules.sales.application.output.repository.OrderLedger;
import com.essenza.draco.modules.sales.application.output.repository.OrderLedger.OrderLine;
import com.essenza.draco.modules.sales.application.output.repository.PurchaseLedger;
import com.essenza.draco.modules.sales.application.output.repository.PurchaseLedger.PurchaseRow;
import com.essenza.draco.modules.sales.application.output.repository.PurchaseLedger.SubOrderRow;
import com.essenza.draco.modules.sales.application.services.order.OrderSoporte;
import com.essenza.draco.modules.sales.domain.model.LineTax;
import com.essenza.draco.modules.sales.domain.model.OrderLineAmounts;
import com.essenza.draco.modules.sales.domain.model.OrderStatus;
import com.essenza.draco.modules.sales.domain.model.order.OrderChannel;
import com.essenza.draco.modules.sales.domain.model.order.OrderEventType;
import com.essenza.draco.modules.sales.domain.model.order.OrderRuleViolation;
import com.essenza.draco.modules.sales.domain.model.purchase.CartSplit.Item;
import com.essenza.draco.modules.sales.domain.model.purchase.PurchaseStatus;
import com.essenza.draco.shared.common.catalog.SkuPricing;
import com.essenza.draco.shared.common.catalog.SkuPricing.SkuSnapshot;
import com.essenza.draco.shared.common.marketplace.OfferStock;
import com.essenza.draco.shared.common.marketplace.OfferStock.OfferQuote;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/**
 * Lógica compartida de la compra multivendedor: líneas de ofertas con su precio e impuesto,
 * detalles de los subpedidos propios y de vendedores, y armado del detalle con el estado derivado.
 * El vendedor de cada línea lo resuelve el servidor desde la oferta; el navegador nunca lo envía.
 */
@Service
public class PurchaseSupport {

    public static final String SALES_VIEW = "VENTAS.VER";
    public static final String SALES_MANAGE = "VENTAS.GESTIONAR";

    final PurchaseLedger purchases;
    final OrderLedger ledger;
    final CreateFullOrderUseCase orders;
    final OrderSoporte soporte;
    final SkuPricing skus;
    final OfferStock offers;
    final ActorProvider actors;
    final String currency;

    public PurchaseSupport(PurchaseLedger purchases, OrderLedger ledger, CreateFullOrderUseCase orders, OrderSoporte soporte,
                           SkuPricing skus, OfferStock offers, ActorProvider actors,
                           @Value("${essenza.marketplace.catalog-currency:COP}") String currency) {
        this.purchases = purchases;
        this.ledger = ledger;
        this.orders = orders;
        this.soporte = soporte;
        this.skus = skus;
        this.offers = offers;
        this.actors = actors;
        this.currency = currency.trim().toUpperCase(Locale.ROOT);
    }

    void addOfferLine(long company, Long orderId, Item item, OfferQuote quote) {
        SkuSnapshot sku = skus.resolve(null, item.skuId());
        if (!sku.sellable()) {
            throw new ConflictException("\"" + sku.name() + "\" (" + sku.code() + ") no está a la venta en el catálogo.");
        }
        OrderLineAmounts amounts = OrderLineAmounts.of(quote.price(), item.quantity(), null);
        LineTax tax = LineTax.included(sku.taxRateId(), sku.taxCode(), sku.taxKind(), sku.taxRate(), amounts.total());
        OrderLine line = ledger.saveLine(new OrderLine(null, orderId, sku.productId(), sku.skuId(), sku.code(), sku.name(),
                amounts.unitPrice(), amounts.quantity(), amounts.discount(), amounts.subtotal(), amounts.total(), tax));
        purchases.setLineOffer(line.id(), item.offerId());
        offers.reserveLine(company, item.offerId(), orderId, line.id(), item.quantity());
    }

    void note(Long orderId, String purchaseNumber, String sellerName, RequestActor actor) {
        soporte.log(orderId, OrderEventType.NOTE, null, null, "Subpedido de la compra " + purchaseNumber
                + (sellerName == null ? " · tienda propia" : " · vendedor " + sellerName), actor.displayName());
    }

    /** Detalles del subpedido propio: los del comprador (con envío y descuento), con la compra como referencia. */
    static SaveOrderDetailsDto ownDetails(SaveOrderDetailsDto d, String number) {
        return new SaveOrderDetailsDto(d.customer(), d.delivery(), d.discount(), d.channel(), d.storeId(), d.warehouseId(),
                d.assignedTo(), d.priority(), number, d.internalNotes(), d.customerNotes(), d.actor());
    }

    /** Subpedido de un vendedor externo: sin descuento, sin tienda ni bodega propias. */
    static SaveOrderDetailsDto sellerDetails(SaveOrderDetailsDto d, String number, boolean carriesShipping) {
        return new SaveOrderDetailsDto(d.customer(), carriesShipping ? d.delivery() : withoutShipping(d.delivery()), null,
                d.channel(), null, null, d.assignedTo(), d.priority(), number, d.internalNotes(), d.customerNotes(), d.actor());
    }

    static SaveOrderDetailsDto.Delivery withoutShipping(SaveOrderDetailsDto.Delivery d) {
        if (d == null) {
            return null;
        }
        return new SaveOrderDetailsDto.Delivery(d.method(), d.pickupStoreId(), d.recipientName(), d.recipientPhone(),
                d.address(), d.addressDetail(), d.countryId(), d.stateId(), d.cityId(), d.country(), d.state(), d.city(),
                d.postalCode(), d.notes(), d.carrierId(), BigDecimal.ZERO, d.promisedDate());
    }

    static String channelOf(SaveOrderDetailsDto details) {
        OrderChannel channel = OrderChannel.parse(details.channel());
        if (channel == OrderChannel.POS) {
            throw new OrderRuleViolation("Las ventas de mostrador se registran desde la caja (POS).");
        }
        return channel.name();
    }

    static PurchaseSummaryDto summary(PurchaseRow row) {
        return new PurchaseSummaryDto(row.id(), row.number(), row.status().name(), row.counts().partiallyCancelled(),
                row.channel(), row.currency(), row.total(), row.counts().total(), row.sellers(), row.customerName(),
                row.customerDocNumber(), row.createdAt());
    }

    PurchaseDetailDto detail(PurchaseRow row) {
        List<SubOrderRow> subOrders = purchases.subOrders(row.id());
        List<OrderStatus> states = subOrders.stream().map(s -> OrderStatus.tryParse(s.state()).orElse(OrderStatus.PENDING))
                .toList();
        BigDecimal pending = subOrders.stream().filter(s -> "PENDING".equals(s.state())).map(SubOrderRow::total)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        PurchaseStatus.Counts counts = PurchaseStatus.Counts.of(states);
        return new PurchaseDetailDto(row.id(), row.number(), PurchaseStatus.derive(counts).name(),
                counts.partiallyCancelled(), row.channel(), row.currency(), row.total(), pending.setScale(2,
                java.math.RoundingMode.HALF_UP), row.customerName(), row.customerDocType(), row.customerDocNumber(),
                row.customerEmail(), row.customerPhone(), row.createdBy(), row.createdByName(), row.createdAt(),
                subOrders.stream().map(s -> new SubOrderDto(s.orderId(), s.orderNumber(), s.state(), s.total(), s.sellerId(),
                        s.sellerName(), "EXTERNAL".equals(s.sellerKind()), s.items(), s.units(), s.paidAt())).toList());
    }

    static String clip(String value, int max) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String text = value.strip();
        return text.length() > max ? text.substring(0, max) : text;
    }
}
