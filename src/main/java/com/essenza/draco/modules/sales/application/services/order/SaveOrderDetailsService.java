package com.essenza.draco.modules.sales.application.services.order;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.order.OrderDto;
import com.essenza.draco.modules.sales.application.dto.order.SaveOrderDetailsDto;
import com.essenza.draco.modules.sales.application.input.order.SaveOrderDetailsUseCase;
import com.essenza.draco.modules.sales.application.output.repository.OrderLedger.OrderDetails;
import com.essenza.draco.modules.sales.application.output.repository.OrderLedger.OrderHeader;
import com.essenza.draco.modules.sales.domain.model.OrderStatus;
import com.essenza.draco.modules.sales.domain.model.order.CustomerInfo;
import com.essenza.draco.modules.sales.domain.model.order.DeliveryInfo;
import com.essenza.draco.modules.sales.domain.model.order.OrderChannel;
import com.essenza.draco.modules.sales.domain.model.order.OrderEventType;
import com.essenza.draco.modules.sales.domain.model.order.OrderRuleViolation;
import com.essenza.draco.shared.exceptions.ConflictException;

@Service
public class SaveOrderDetailsService implements SaveOrderDetailsUseCase {

    private final OrderDetailsSupport support;

    public SaveOrderDetailsService(OrderDetailsSupport support) {
        this.support = support;
    }

    @Override
    @Transactional
    public OrderDto saveDetails(Long orderId, SaveOrderDetailsDto input) {
        OrderHeader lock = support.ledger.lockOrder(orderId).orElseThrow(() -> OrderSoporte.notFound(orderId));
        OrderStatus status = OrderStatus.tryParse(lock.state()).orElse(OrderStatus.PENDING);
        if (status == OrderStatus.DELIVERED || status == OrderStatus.CANCELLED) {
            throw new ConflictException("La orden está " + status + ": ya no se puede editar.");
        }
        OrderDetails current = support.soporte.details(orderId);
        boolean pending = status == OrderStatus.PENDING;
        boolean shipped = status == OrderStatus.SHIPPED;

        OrderChannel channel = input.channel() == null ? OrderChannel.parse(current.channel()) : OrderChannel.parse(input.channel());
        if (!Objects.equals(channel.name(), current.channel())
                && (OrderChannel.POS.name().equals(current.channel()) || channel == OrderChannel.POS)) {
            throw new OrderRuleViolation("El canal de las ventas de mostrador (POS) no se cambia.");
        }
        CustomerInfo customer = input.customer() == null ? current.customer() : OrderDetailsSupport.customerOf(input.customer(), current.customer());
        DeliveryInfo delivery = input.delivery() == null ? current.delivery() : OrderDetailsSupport.deliveryOf(input.delivery(), current.delivery());
        if (!delivery.equals(current.delivery())) {
            if (shipped) {
                throw new ConflictException("La orden ya se despachó: la entrega no se puede cambiar.");
            }
            if (!pending && delivery.shippingAmount().compareTo(current.delivery().shippingAmount()) != 0) {
                throw new ConflictException("El costo de envío solo se cambia mientras la orden está pendiente (cambia el total cobrado).");
            }
        }
        OrderDetails next = support.header(current, input, customer, delivery, channel);
        if (!Objects.equals(next.warehouseId(), current.warehouseId())) {
            if (!pending) {
                throw new ConflictException("La bodega de despacho solo se cambia mientras la orden está pendiente.");
            }
        }

        List<String> changed = new ArrayList<>();
        if (!customer.equals(current.customer())) {
            changed.add("customer");
        }
        if (!delivery.equals(current.delivery())) {
            changed.add("delivery");
        }
        if (!Objects.equals(next.storeId(), current.storeId()) || !Objects.equals(next.warehouseId(), current.warehouseId())
                || !Objects.equals(next.assignedTo(), current.assignedTo()) || next.priority() != current.priority()
                || !Objects.equals(next.channel(), current.channel())) {
            changed.add("origin");
        }
        if (!Objects.equals(next.internalNotes(), current.internalNotes())
                || !Objects.equals(next.customerNotes(), current.customerNotes())) {
            changed.add("notes");
        }
        if (!Objects.equals(next.complementaryOrder(), current.complementaryOrder())) {
            changed.add("reference");
        }
        support.ledger.saveDetails(orderId, next);
        if (changed.contains("customer")) {
            support.customerSync.fromOrder(customer);
        }
        if (!Objects.equals(next.warehouseId(), current.warehouseId()) && lock.stockManaged()) {
            support.moveReservations(orderId, lock, next.warehouseId());
        }
        boolean discountChanged = input.discount() != null && support.applyDiscount(orderId, current, input.discount(), pending, true);
        if (pending && (discountChanged || changed.contains("delivery"))) {
            support.soporte.reprice(orderId);
        }
        if (!changed.isEmpty()) {
            support.soporte.log(orderId, OrderEventType.EDITED, null, null, String.join(",", changed), input.actor());
        }
        return support.soporte.view(orderId);
    }
}
