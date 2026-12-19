package com.essenza.draco.modules.sales.application.services.order;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.order.ChangeOrderStatusDto;
import com.essenza.draco.modules.sales.application.dto.order.OrderDto;
import com.essenza.draco.modules.sales.application.input.order.ChangeOrderStatusUseCase;
import com.essenza.draco.modules.sales.domain.model.OrderStatus;
import com.essenza.draco.modules.sales.domain.model.order.OrderEventType;

/** Cambia el estado por la máquina de transiciones (reservas, abonos y efectos colaterales). */
@Service
@Transactional
public class ChangeOrderStatusService implements ChangeOrderStatusUseCase {

    private final OrderCrudSupport support;
    private final OrderTransitions transitions;

    public ChangeOrderStatusService(OrderCrudSupport support, OrderTransitions transitions) {
        this.support = support;
        this.transitions = transitions;
    }

    @Override
    public OrderDto changeStatus(Long id, ChangeOrderStatusDto input) {
        transitions.apply(id, OrderStatus.parse(input.state()), input.reason(), OrderEventType.STATUS, null, null);
        return support.view(id);
    }
}
