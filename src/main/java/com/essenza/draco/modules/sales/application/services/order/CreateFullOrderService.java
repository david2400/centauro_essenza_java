package com.essenza.draco.modules.sales.application.services.order;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.order.CreateFullOrderDto;
import com.essenza.draco.modules.sales.application.dto.order.OrderDto;
import com.essenza.draco.modules.sales.application.dto.order.SaveOrderDetailsDto;
import com.essenza.draco.modules.sales.application.dto.product_order.CreateProductOrderDto;
import com.essenza.draco.modules.sales.application.input.order.CreateFullOrderUseCase;
import com.essenza.draco.modules.sales.application.output.repository.OrderLedger.OrderDetails;
import com.essenza.draco.modules.sales.domain.model.OrderStatus;
import com.essenza.draco.modules.sales.domain.model.order.CustomerInfo;
import com.essenza.draco.modules.sales.domain.model.order.DeliveryInfo;
import com.essenza.draco.modules.sales.domain.model.order.OrderChannel;
import com.essenza.draco.modules.sales.domain.model.order.OrderEventType;
import com.essenza.draco.modules.sales.domain.model.order.OrderRuleViolation;

@Service
public class CreateFullOrderService implements CreateFullOrderUseCase {

    private final OrderDetailsSupport support;

    public CreateFullOrderService(OrderDetailsSupport support) {
        this.support = support;
    }

    @Override
    @Transactional
    public OrderDto createFull(CreateFullOrderDto input) {
        SaveOrderDetailsDto details = input.details();
        OrderChannel channel = OrderChannel.parse(details.channel());
        if (channel == OrderChannel.POS) {
            throw new OrderRuleViolation("Las ventas de mostrador se registran desde la caja (POS).");
        }
        CustomerInfo customer = OrderDetailsSupport.customerOf(details.customer(), CustomerInfo.EMPTY);
        customer.requireContact();
        DeliveryInfo delivery = OrderDetailsSupport.deliveryOf(details.delivery(), DeliveryInfo.NONE);
        delivery.requireShippingAddress();

        Long id = support.ledger.createOrder(SoporteText.clean(details.complementaryOrder(), 255), channel.name(), null);
        OrderDetails empty = support.soporte.details(id);
        OrderDetails header = support.header(empty, details, customer, delivery, channel);
        support.ledger.saveDetails(id, header);
        support.customerSync.fromOrder(customer);
        for (CreateFullOrderDto.Line line : input.lines()) {
            support.lines.create(CreateProductOrderDto.builder().orderId(id).productId(line.productId()).skuId(line.skuId())
                    .quantity(line.quantity()).discount(line.discount()).build(), false);
        }
        if (details.discount() != null) {
            support.applyDiscount(id, empty, details.discount(), true, false);
        }
        support.soporte.reprice(id);
        support.soporte.log(id, OrderEventType.CREATED, null, OrderStatus.PENDING.name(), null, details.actor());
        return support.soporte.view(id);
    }
}
