package com.essenza.draco.modules.sales.application.services.order;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.order.OrderActionDto;
import com.essenza.draco.modules.sales.application.dto.order.OrderDto;
import com.essenza.draco.modules.sales.application.input.order.PickAllOrderUseCase;
import com.essenza.draco.modules.sales.application.output.repository.OrderLedger.LineState;
import com.essenza.draco.modules.sales.domain.model.OrderStatus;
import com.essenza.draco.modules.sales.domain.model.order.Fulfillment;

@Service
public class PickAllOrderService implements PickAllOrderUseCase {

    private final FulfillmentSupport support;

    public PickAllOrderService(FulfillmentSupport support) {
        this.support = support;
    }

    /** Prepara todas las líneas de una vez. */
    @Override
    @Transactional
    public OrderDto pickAll(Long orderId, OrderActionDto input) {
        OrderStatus status = support.status(orderId);
        Fulfillment.checkCanPick(status);
        List<String> changes = new ArrayList<>();
        for (LineState line : support.ledger.lineStates(orderId)) {
            if (line.picked() != line.quantity()) {
                support.ledger.setPicked(line.id(), line.quantity());
                changes.add(line.label() + " " + line.quantity() + "/" + line.quantity());
            }
        }
        support.afterPicking(orderId, status, changes, input == null ? null : input.actor());
        return support.soporte.view(orderId);
    }
}
