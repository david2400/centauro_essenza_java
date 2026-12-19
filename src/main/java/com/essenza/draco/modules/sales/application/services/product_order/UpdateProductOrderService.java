package com.essenza.draco.modules.sales.application.services.product_order;

import static com.essenza.draco.modules.sales.domain.model.order.OrderEventType.LINES;

import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.product_order.ProductOrderDto;
import com.essenza.draco.modules.sales.application.dto.product_order.UpdateProductOrderDto;
import com.essenza.draco.modules.sales.application.input.product_order.UpdateProductOrderUseCase;
import com.essenza.draco.modules.sales.application.output.repository.OrderLedger.OrderHeader;
import com.essenza.draco.modules.sales.application.output.repository.OrderLedger.OrderLine;
import com.essenza.draco.modules.sales.domain.model.LineTax;
import com.essenza.draco.modules.sales.domain.model.OrderLineAmounts;
import com.essenza.draco.shared.common.catalog.SkuPricing;
import com.essenza.draco.shared.common.catalog.SkuPricing.SkuSnapshot;
import com.essenza.draco.shared.exceptions.NotFoundException;

/** Edita una línea de una orden pendiente: no se mueve a otra orden y recalcula la reserva. */
@Service
@Transactional
public class UpdateProductOrderService implements UpdateProductOrderUseCase {

    private final ProductOrderSupport support;
    private final SkuPricing skuPricing;

    public UpdateProductOrderService(ProductOrderSupport support, SkuPricing skuPricing) {
        this.support = support;
        this.skuPricing = skuPricing;
    }

    @Override
    public ProductOrderDto update(Long id, UpdateProductOrderDto input) {
        OrderLine current = support.ledger.findLine(id)
                .orElseThrow(() -> new NotFoundException("No se encontró la línea " + id + "."));
        if (input.getOrderId() != null && !Objects.equals(input.getOrderId(), current.orderId())) {
            throw new IllegalArgumentException("Una línea no se puede mover a otra orden.");
        }
        OrderHeader order = support.pendingOrder(current.orderId());

        boolean skuChanged = (input.getSkuId() != null && !Objects.equals(input.getSkuId(), current.skuId()))
                || (input.getSkuId() == null && input.getProductId() != null
                && !Objects.equals(input.getProductId(), current.productId()));
        Long productId = current.productId();
        Long skuId = current.skuId();
        String code = current.skuCode();
        String name = current.productName();
        java.math.BigDecimal unitPrice = current.unitPrice();
        LineTax tax = current.tax();
        boolean needsSnapshot = skuChanged || skuId == null || unitPrice == null;
        if (needsSnapshot || tax == null) {
            SkuSnapshot sku = skuPricing.resolve(skuChanged ? input.getProductId() : current.productId(),
                    skuChanged ? input.getSkuId() : current.skuId());
            if (needsSnapshot) {
                ProductOrderSupport.sellable(sku);
                productId = sku.productId();
                skuId = sku.skuId();
                code = sku.code();
                name = sku.name();
                unitPrice = sku.unitPrice();
            }
            tax = ProductOrderSupport.taxOf(sku, java.math.BigDecimal.ZERO);
        }
        Integer quantity = input.getQuantity() != null ? input.getQuantity() : current.quantity();
        OrderLineAmounts amounts = OrderLineAmounts.of(unitPrice, quantity,
                input.getDiscount() != null ? input.getDiscount() : current.discount());
        OrderLine line = support.ledger.saveLine(new OrderLine(id, order.id(), productId, skuId, code, name, amounts.unitPrice(),
                amounts.quantity(), amounts.discount(), amounts.subtotal(), amounts.total(), tax.forTotal(amounts.total())));
        support.reserve(order, line);
        support.soporte.reprice(order.id());
        support.soporte.log(order.id(), LINES, null, null, "~ " + ProductOrderSupport.label(line) + " × " + line.quantity(), null);
        return support.priced(line);
    }
}
