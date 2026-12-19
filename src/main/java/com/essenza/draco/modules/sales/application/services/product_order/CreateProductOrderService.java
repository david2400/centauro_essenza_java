package com.essenza.draco.modules.sales.application.services.product_order;

import static com.essenza.draco.modules.sales.domain.model.order.OrderEventType.LINES;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.product_order.CreateProductOrderDto;
import com.essenza.draco.modules.sales.application.dto.product_order.ProductOrderDto;
import com.essenza.draco.modules.sales.application.input.product_order.CreateProductOrderUseCase;
import com.essenza.draco.modules.sales.application.output.repository.OrderLedger.OrderHeader;
import com.essenza.draco.modules.sales.application.output.repository.OrderLedger.OrderLine;
import com.essenza.draco.modules.sales.domain.model.LineTax;
import com.essenza.draco.modules.sales.domain.model.OrderLineAmounts;
import com.essenza.draco.shared.common.catalog.SkuPricing;
import com.essenza.draco.shared.common.catalog.SkuPricing.SkuSnapshot;

/** Agrega una línea a una orden pendiente: resuelve el SKU, congela precio e impuesto y reserva el stock. */
@Service
@Transactional
public class CreateProductOrderService implements CreateProductOrderUseCase {

    private final ProductOrderSupport support;
    private final SkuPricing skuPricing;

    public CreateProductOrderService(ProductOrderSupport support, SkuPricing skuPricing) {
        this.support = support;
        this.skuPricing = skuPricing;
    }

    @Override
    public ProductOrderDto create(CreateProductOrderDto input) {
        return create(input, true);
    }

    /** Agrega la línea; {@code audit} = false al crear la orden completa (la creación ya queda registrada). */
    public ProductOrderDto create(CreateProductOrderDto input, boolean audit) {
        if (input.getOrderId() == null) {
            throw new IllegalArgumentException("Indica la orden (order_id) de la línea.");
        }
        OrderHeader order = support.pendingOrder(input.getOrderId());
        SkuSnapshot sku = ProductOrderSupport.sellable(skuPricing.resolve(input.getProductId(), input.getSkuId()));
        OrderLineAmounts amounts = OrderLineAmounts.of(sku.unitPrice(), input.getQuantity(), input.getDiscount());
        OrderLine line = support.ledger.saveLine(new OrderLine(null, order.id(), sku.productId(), sku.skuId(), sku.code(), sku.name(),
                amounts.unitPrice(), amounts.quantity(), amounts.discount(), amounts.subtotal(), amounts.total(),
                ProductOrderSupport.taxOf(sku, amounts.total())));
        support.reserve(order, line);
        support.soporte.reprice(order.id());
        if (audit) {
            support.soporte.log(order.id(), LINES, null, null, "+ " + ProductOrderSupport.label(line) + " × " + line.quantity(), null);
        }
        return support.priced(line);
    }
}
