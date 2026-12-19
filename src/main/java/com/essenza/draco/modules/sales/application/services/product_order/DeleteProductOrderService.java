package com.essenza.draco.modules.sales.application.services.product_order;

import static com.essenza.draco.modules.sales.domain.model.order.OrderEventType.LINES;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.input.product_order.DeleteProductOrderUseCase;
import com.essenza.draco.modules.sales.application.output.repository.OrderLedger.OrderHeader;
import com.essenza.draco.modules.sales.application.output.repository.OrderLedger.OrderLine;

/** Quita una línea de una orden pendiente y libera su reserva. */
@Service
@Transactional
public class DeleteProductOrderService implements DeleteProductOrderUseCase {

    private final ProductOrderSupport support;

    public DeleteProductOrderService(ProductOrderSupport support) {
        this.support = support;
    }

    @Override
    public boolean deleteById(Long id) {
        Optional<OrderLine> current = support.ledger.findLine(id);
        if (current.isEmpty()) {
            return false;
        }
        OrderHeader order = support.pendingOrder(current.get().orderId());
        if (order.stockManaged() && current.get().skuId() != null) {
            support.reservations.reserveLine(order.id(), id, current.get().productId(), current.get().skuId(), 0,
                    support.expiresAt(order));
        }
        support.ledger.deleteLine(id);
        support.soporte.reprice(order.id());
        support.soporte.log(order.id(), LINES, null, null, "- " + ProductOrderSupport.label(current.get()) + " × " + current.get().quantity(),
                null);
        return true;
    }
}
