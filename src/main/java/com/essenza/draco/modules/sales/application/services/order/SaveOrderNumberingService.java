package com.essenza.draco.modules.sales.application.services.order;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.order.OrderNumberingDto;
import com.essenza.draco.modules.sales.application.input.order.SaveOrderNumberingUseCase;
import com.essenza.draco.modules.sales.domain.model.order.OrderNumber;

@Service
public class SaveOrderNumberingService implements SaveOrderNumberingUseCase {

    private final OrderInsightsSupport support;

    public SaveOrderNumberingService(OrderInsightsSupport support) {
        this.support = support;
    }

    @Override
    @Transactional
    public OrderNumberingDto saveNumbering(OrderNumberingDto input) {
        support.ledger.lockNumbering();
        OrderNumber numbering = new OrderNumber(input.prefix(), input.padding(), input.nextNumber());
        support.ledger.saveNumbering(numbering);
        return GetOrderNumberingService.toDto(numbering);
    }
}
