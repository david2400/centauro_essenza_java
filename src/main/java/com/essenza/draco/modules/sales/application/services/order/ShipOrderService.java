package com.essenza.draco.modules.sales.application.services.order;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.order.OrderDto;
import com.essenza.draco.modules.sales.application.dto.order.ShipOrderDto;
import com.essenza.draco.modules.sales.application.input.order.ShipOrderUseCase;
import com.essenza.draco.modules.sales.application.output.repository.OrderLedger.OrderDetails;
import com.essenza.draco.modules.sales.domain.model.OrderStatus;
import com.essenza.draco.modules.sales.domain.model.order.Fulfillment;
import com.essenza.draco.modules.sales.domain.model.order.OrderEventType;
import com.essenza.draco.modules.sales.domain.model.order.OrderRuleViolation;

@Service
public class ShipOrderService implements ShipOrderUseCase {

    private final FulfillmentSupport support;

    public ShipOrderService(FulfillmentSupport support) {
        this.support = support;
    }

    @Override
    @Transactional
    public OrderDto ship(Long orderId, ShipOrderDto input) {
        OrderStatus status = support.status(orderId);
        OrderDetails details = support.soporte.details(orderId);
        Long carrierId = input.carrierId() != null ? input.carrierId() : details.delivery().carrierId();
        String tracking = OrderSoporte.blankToNull(input.trackingNumber());
        Fulfillment.checkCanShip(status, details.delivery(), carrierId, tracking);
        if (carrierId != null && !support.references.carrierActive(carrierId)) {
            throw new OrderRuleViolation("La transportadora " + carrierId + " no existe o está inactiva.");
        }
        support.ledger.setShipment(orderId, carrierId, tracking);
        String message = String.join(" · ", java.util.stream.Stream.of(tracking, OrderSoporte.blankToNull(input.note()))
                .filter(java.util.Objects::nonNull).toList());
        support.transitions.apply(orderId, OrderStatus.SHIPPED, null, OrderEventType.SHIPPED, message.isEmpty() ? null : message,
                input.actor());
        return support.soporte.view(orderId);
    }
}
