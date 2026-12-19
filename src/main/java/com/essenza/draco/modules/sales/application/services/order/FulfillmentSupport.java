package com.essenza.draco.modules.sales.application.services.order;

import java.util.List;

import org.springframework.stereotype.Service;

import com.essenza.draco.modules.sales.application.dto.order.OrderActionDto;
import com.essenza.draco.modules.sales.application.output.repository.OrderLedger;
import com.essenza.draco.modules.sales.application.output.repository.OrderReferences;
import com.essenza.draco.modules.sales.domain.model.OrderStatus;
import com.essenza.draco.modules.sales.domain.model.order.OrderEventType;
import com.essenza.draco.modules.sales.domain.model.order.OrderRuleViolation;

/**
 * Lógica compartida de la preparación y despacho: estado bajo bloqueo, bitácora del picking y
 * transición a PROCESSING al preparar la primera unidad.
 */
@Service
public class FulfillmentSupport {

    final OrderLedger ledger;
    final OrderReferences references;
    final OrderTransitions transitions;
    final OrderSoporte soporte;

    public FulfillmentSupport(OrderLedger ledger, OrderReferences references, OrderTransitions transitions,
                              OrderSoporte soporte) {
        this.ledger = ledger;
        this.references = references;
        this.transitions = transitions;
        this.soporte = soporte;
    }

    OrderStatus status(Long orderId) {
        return OrderStatus.tryParse(transitions.lock(orderId).state())
                .orElseThrow(() -> new OrderRuleViolation("La orden " + orderId + " tiene un estado desconocido."));
    }

    void afterPicking(Long orderId, OrderStatus status, List<String> changes, String actor) {
        if (changes.isEmpty()) {
            return;
        }
        soporte.log(orderId, OrderEventType.PICKED, null, null, String.join(", ", changes), actor);
        if (status == OrderStatus.PAID) {
            transitions.apply(orderId, OrderStatus.PROCESSING, null, OrderEventType.STATUS, null, actor);
        }
    }

    static String note(OrderActionDto input) {
        return input == null ? null : OrderSoporte.blankToNull(input.note());
    }

    static String actor(OrderActionDto input) {
        return input == null ? null : input.actor();
    }
}
