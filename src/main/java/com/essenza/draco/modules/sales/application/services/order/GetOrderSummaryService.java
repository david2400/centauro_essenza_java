package com.essenza.draco.modules.sales.application.services.order;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.order.OrderFilter;
import com.essenza.draco.modules.sales.application.dto.order.OrderSummaryDto;
import com.essenza.draco.modules.sales.application.input.order.GetOrderSummaryUseCase;

@Service
public class GetOrderSummaryService implements GetOrderSummaryUseCase {

    private final OrderInsightsSupport support;

    public GetOrderSummaryService(OrderInsightsSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public OrderSummaryDto summary(OrderFilter filter) {
        return support.insights.summary(filter == null ? OrderFilter.NONE : filter);
    }
}
