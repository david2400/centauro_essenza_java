package com.essenza.draco.modules.sales.application.services.order;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.order.ChangeOrderStatusDto;
import com.essenza.draco.modules.sales.application.dto.order.OrderDto;
import com.essenza.draco.modules.sales.application.dto.order.UpdateOrderDto;
import com.essenza.draco.modules.sales.application.input.order.ChangeOrderStatusUseCase;
import com.essenza.draco.modules.sales.application.input.order.UpdateOrderUseCase;
import com.essenza.draco.modules.sales.application.output.repository.OrderLedger;
import com.essenza.draco.modules.sales.application.output.repository.OrderLedger.OrderHeader;
import com.essenza.draco.modules.sales.domain.model.order.OrderEventType;

/** Edita los datos complementarios; si cambia el estado, pasa por la máquina de transiciones. */
@Service
@Transactional
public class UpdateOrderService implements UpdateOrderUseCase {

    private final OrderCrudSupport support;
    private final OrderLedger ledger;
    private final ChangeOrderStatusUseCase changeStatus;

    public UpdateOrderService(OrderCrudSupport support, OrderLedger ledger, ChangeOrderStatusUseCase changeStatus) {
        this.support = support;
        this.ledger = ledger;
        this.changeStatus = changeStatus;
    }

    @Override
    public OrderDto update(Long id, UpdateOrderDto input) {
        OrderHeader header = support.header(id);
        ledger.updateComplementary(id, input.getComplementaryOrder());
        support.soporte.log(id, OrderEventType.EDITED, null, null, "reference", null);
        if (input.getState() != null && !input.getState().isBlank() && !input.getState().equalsIgnoreCase(header.state())) {
            return changeStatus.changeStatus(id, new ChangeOrderStatusDto(input.getState(), null));
        }
        return support.view(id);
    }
}
