package com.essenza.draco.modules.sales.application.services.order;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.order.CustomerLookupDto;
import com.essenza.draco.modules.sales.application.input.order.LookupOrderCustomersUseCase;

@Service
public class LookupOrderCustomersService implements LookupOrderCustomersUseCase {

    private final OrderInsightsSupport support;

    public LookupOrderCustomersService(OrderInsightsSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerLookupDto> customers(String query) {
        String q = query == null ? "" : query.trim();
        if (q.length() < 2) {
            return List.of();
        }
        return support.insights.customers(q, 10);
    }
}
