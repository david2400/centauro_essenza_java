package com.essenza.draco.modules.sales.application.services.order;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.order.OrderNumberingDto;
import com.essenza.draco.modules.sales.application.input.order.GetOrderNumberingUseCase;
import com.essenza.draco.modules.sales.domain.model.order.OrderNumber;

@Service
public class GetOrderNumberingService implements GetOrderNumberingUseCase {

    private final OrderInsightsSupport support;

    public GetOrderNumberingService(OrderInsightsSupport support) {
        this.support = support;
    }

    @Override
    @Transactional
    public OrderNumberingDto numbering() {
        OrderNumber numbering = support.ledger.lockNumbering();
        return toDto(numbering);
    }

    static OrderNumberingDto toDto(OrderNumber numbering) {
        return new OrderNumberingDto(numbering.prefix(), numbering.padding(), numbering.next(), numbering.current());
    }
}
