package com.essenza.draco.modules.sales.application.services.order;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.order.CreateOrderDto;
import com.essenza.draco.modules.sales.application.dto.order.OrderDto;
import com.essenza.draco.modules.sales.application.input.order.CreateOrderUseCase;
import com.essenza.draco.modules.sales.application.output.repository.OrderLedger;
import com.essenza.draco.modules.sales.domain.model.OrderStatus;
import com.essenza.draco.modules.sales.domain.model.order.OrderEventType;

/** Crea la orden siempre pendiente; el estado cambia cuando tenga líneas. */
@Service
@Transactional
public class CreateOrderService implements CreateOrderUseCase {

    private final OrderCrudSupport support;
    private final OrderLedger ledger;

    public CreateOrderService(OrderCrudSupport support, OrderLedger ledger) {
        this.support = support;
        this.ledger = ledger;
    }

    @Override
    public OrderDto create(CreateOrderDto input) {
        if (input.getState() != null && !input.getState().isBlank()
                && OrderStatus.tryParse(input.getState()).orElse(null) != OrderStatus.PENDING) {
            throw new IllegalArgumentException("Las órdenes se crean pendientes (PENDING); cambia el estado cuando tenga líneas.");
        }
        Long id = ledger.createOrder(input.getComplementaryOrder());
        support.soporte.log(id, OrderEventType.CREATED, null, OrderStatus.PENDING.name(), null, null);
        return support.view(id);
    }
}
