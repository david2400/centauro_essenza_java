package com.essenza.draco.modules.sales.application.services.product_order;

import java.time.Duration;
import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.essenza.draco.modules.sales.application.dto.product_order.ProductOrderDto;
import com.essenza.draco.modules.sales.application.output.repository.OrderLedger;
import com.essenza.draco.modules.sales.application.output.repository.OrderLedger.OrderHeader;
import com.essenza.draco.modules.sales.application.output.repository.OrderLedger.OrderLine;
import com.essenza.draco.modules.sales.domain.model.LineTax;
import com.essenza.draco.modules.sales.domain.model.OrderStatus;
import com.essenza.draco.shared.common.catalog.SkuPricing.SkuSnapshot;
import com.essenza.draco.shared.common.inventory.StockReservations;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.exceptions.NotFoundException;

/**
 * Reglas compartidas de las líneas de la orden: solo se modifican en órdenes pendientes de la
 * tienda (no subpedidos de vendedores), el SKU debe estar a la venta, la reserva vence con la
 * orden y el impuesto se congela en la línea.
 */
@Service
public class ProductOrderSupport {

    final OrderLedger ledger;
    final StockReservations reservations;
    final Duration reservationTtl;
    final com.essenza.draco.modules.sales.application.services.order.OrderSoporte soporte;

    public ProductOrderSupport(OrderLedger ledger, StockReservations reservations,
                               @Value("${essenza.orders.reservation-ttl:PT24H}") Duration reservationTtl,
                               com.essenza.draco.modules.sales.application.services.order.OrderSoporte soporte) {
        this.ledger = ledger;
        this.reservations = reservations;
        this.reservationTtl = reservationTtl;
        this.soporte = soporte;
    }

    OrderHeader pendingOrder(Long orderId) {
        OrderHeader order = ledger.lockOrder(orderId)
                .orElseThrow(() -> new NotFoundException("No se encontró la orden " + orderId + "."));
        if (OrderStatus.tryParse(order.state()).orElse(null) != OrderStatus.PENDING) {
            throw new ConflictException("Solo se modifican las líneas de una orden pendiente (la orden " + orderId
                    + " está " + order.state() + ").");
        }
        if (ledger.marketplaceLink(orderId).map(OrderLedger.MarketplaceLink::thirdParty).orElse(false)) {
            throw new ConflictException("La orden " + orderId + " es el subpedido de un vendedor externo: sus productos "
                    + "salen de la oferta del vendedor. Cancélalo y registra otra compra para cambiarlos.");
        }
        return order;
    }

    static SkuSnapshot sellable(SkuSnapshot sku) {
        if (!sku.sellable()) {
            throw new ConflictException("\"" + sku.name() + "\" (" + sku.code()
                    + ") no está a la venta: el SKU está inactivo o el producto no está publicado.");
        }
        return sku;
    }

    /** Impuesto incluido en el total con la tarifa vigente del producto (se congela en la línea). */
    static LineTax taxOf(SkuSnapshot sku, java.math.BigDecimal total) {
        return LineTax.included(sku.taxRateId(), sku.taxCode(), sku.taxKind(), sku.taxRate(), total);
    }

    void reserve(OrderHeader order, OrderLine line) {
        if (order.stockManaged()) {
            reservations.reserveLine(order.id(), line.id(), line.productId(), line.skuId(), line.quantity(), expiresAt(order),
                    ledger.saleWarehouse(order.id()).orElse(null));
        }
    }

    Instant expiresAt(OrderHeader order) {
        Instant base = order.createdAt() != null ? order.createdAt() : Instant.now();
        return base.plus(reservationTtl);
    }

    /** La línea con el total y el impuesto que dejó el reparto del descuento global. */
    ProductOrderDto priced(OrderLine line) {
        ProductOrderDto dto = toDto(line);
        ledger.lineStates(line.orderId()).stream().filter(state -> state.id().equals(line.id())).findFirst().ifPresent(state -> {
            dto.setOrderDiscount(state.orderDiscount());
            dto.setTotal(state.total());
            if (state.tax() != null) {
                dto.setTaxBase(state.tax().base());
                dto.setTaxAmount(state.tax().amount());
            }
        });
        return dto;
    }

    static String label(OrderLine line) {
        return line.skuCode() != null ? line.skuCode() : line.productName() != null ? line.productName() : "#" + line.productId();
    }

    static ProductOrderDto toDto(OrderLine line) {
        return ProductOrderDto.builder()
                .id(line.id())
                .orderId(line.orderId())
                .productId(line.productId())
                .skuId(line.skuId())
                .skuCode(line.skuCode())
                .productName(line.productName())
                .unitPrice(line.unitPrice())
                .quantity(line.quantity())
                .discount(line.discount())
                .subtotal(line.subtotal())
                .total(line.total())
                .taxRateId(line.tax() == null ? null : line.tax().rateId())
                .taxCode(line.tax() == null ? null : line.tax().code())
                .taxRate(line.tax() == null ? null : line.tax().rate())
                .taxBase(line.tax() == null ? null : line.tax().base())
                .taxAmount(line.tax() == null ? null : line.tax().amount())
                .build();
    }
}
