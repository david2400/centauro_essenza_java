package com.essenza.draco.modules.sales.application.services.order;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.order.OrderDto;
import com.essenza.draco.modules.sales.application.dto.order.PickOrderDto;
import com.essenza.draco.modules.sales.application.input.order.PickOrderUseCase;
import com.essenza.draco.modules.sales.application.output.repository.OrderLedger.LineState;
import com.essenza.draco.modules.sales.domain.model.OrderStatus;
import com.essenza.draco.modules.sales.domain.model.order.Fulfillment;
import com.essenza.draco.modules.sales.domain.model.order.OrderRuleViolation;

@Service
public class PickOrderService implements PickOrderUseCase {

    private final FulfillmentSupport support;

    public PickOrderService(FulfillmentSupport support) {
        this.support = support;
    }

    @Override
    @Transactional
    public OrderDto pick(Long orderId, PickOrderDto input) {
        OrderStatus status = support.status(orderId);
        Fulfillment.checkCanPick(status);
        Map<Long, LineState> lines = new LinkedHashMap<>();
        support.ledger.lineStates(orderId).forEach(line -> lines.put(line.id(), line));
        List<String> changes = new ArrayList<>();
        for (PickOrderDto.Line requested : input.lines()) {
            LineState line = lines.get(requested.lineId());
            if (line == null) {
                throw new OrderRuleViolation("La línea " + requested.lineId() + " no pertenece a la orden " + orderId + ".");
            }
            int picked = Fulfillment.checkPicked(OrderTransitions.pickLine(line), requested.pickedQuantity());
            if (picked != line.picked()) {
                support.ledger.setPicked(line.id(), picked);
                changes.add(line.label() + " " + picked + "/" + line.quantity());
            }
        }
        support.afterPicking(orderId, status, changes, input.actor());
        return support.soporte.view(orderId);
    }
}
