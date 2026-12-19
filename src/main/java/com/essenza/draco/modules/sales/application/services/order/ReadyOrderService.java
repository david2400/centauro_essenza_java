package com.essenza.draco.modules.sales.application.services.order;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.order.OrderActionDto;
import com.essenza.draco.modules.sales.application.dto.order.OrderDto;
import com.essenza.draco.modules.sales.application.input.order.ReadyOrderUseCase;
import com.essenza.draco.modules.sales.domain.model.OrderStatus;
import com.essenza.draco.modules.sales.domain.model.order.OrderEventType;
import com.essenza.draco.modules.sales.domain.model.order.OrderRuleViolation;

@Service
public class ReadyOrderService implements ReadyOrderUseCase {

    private final FulfillmentSupport support;

    public ReadyOrderService(FulfillmentSupport support) {
        this.support = support;
    }

    @Override
    @Transactional
    public OrderDto ready(Long orderId, OrderActionDto input) {
        OrderStatus status = support.status(orderId);
        if (!status.canTransitionTo(OrderStatus.READY)) {
            throw new OrderRuleViolation("Solo una orden pagada o en preparación puede quedar lista (la orden está " + status + ").");
        }
        support.transitions.apply(orderId, OrderStatus.READY, null, OrderEventType.STATUS, FulfillmentSupport.note(input),
                FulfillmentSupport.actor(input));
        return support.soporte.view(orderId);
    }
}
