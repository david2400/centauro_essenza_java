package com.essenza.draco.modules.sales.application.services.order;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.order.OrderActionDto;
import com.essenza.draco.modules.sales.application.dto.order.OrderDto;
import com.essenza.draco.modules.sales.application.input.order.DeliverOrderUseCase;
import com.essenza.draco.modules.sales.domain.model.OrderStatus;
import com.essenza.draco.modules.sales.domain.model.order.Fulfillment;
import com.essenza.draco.modules.sales.domain.model.order.OrderEventType;

@Service
public class DeliverOrderService implements DeliverOrderUseCase {

    private final FulfillmentSupport support;

    public DeliverOrderService(FulfillmentSupport support) {
        this.support = support;
    }

    @Override
    @Transactional
    public OrderDto deliver(Long orderId, OrderActionDto input) {
        OrderStatus status = support.status(orderId);
        Fulfillment.checkCanDeliver(status, support.soporte.details(orderId).delivery());
        support.transitions.apply(orderId, OrderStatus.DELIVERED, null, OrderEventType.DELIVERED, FulfillmentSupport.note(input),
                FulfillmentSupport.actor(input));
        return support.soporte.view(orderId);
    }
}
