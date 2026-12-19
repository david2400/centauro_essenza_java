package com.essenza.draco.modules.sales.application.services.customer;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.customer.CustomerDtos.CustomerSummaryDto;
import com.essenza.draco.modules.sales.application.input.customer.SearchCustomersUseCase;
import com.essenza.draco.shared.security.RequestActor;

@Service
public class SearchCustomersService implements SearchCustomersUseCase {

    private final CustomerSupport support;

    public SearchCustomersService(CustomerSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CustomerSummaryDto> search(String q, Pageable pageable) {
        RequestActor actor = support.actors.current().requireAny(CustomerSupport.SALES_VIEW, CustomerSupport.SALES_MANAGE);
        return support.customers.search(actor.companyId(), q, pageable).map(c -> new CustomerSummaryDto(c.id(), c.kind(), c.docType(),
                c.docNumber(), c.name(), c.email(), c.phone(), c.billingCity(), c.marketingConsent(), c.ordersCount(),
                c.totalSpent(), c.lastOrderAt()));
    }
}
