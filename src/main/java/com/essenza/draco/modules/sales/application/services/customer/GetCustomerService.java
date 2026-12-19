package com.essenza.draco.modules.sales.application.services.customer;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.customer.CustomerDtos.CustomerDetailDto;
import com.essenza.draco.modules.sales.application.input.customer.GetCustomerUseCase;
import com.essenza.draco.shared.security.RequestActor;

@Service
public class GetCustomerService implements GetCustomerUseCase {

    private final CustomerSupport support;

    public GetCustomerService(CustomerSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerDetailDto get(long id) {
        RequestActor actor = support.actors.current().requireAny(CustomerSupport.SALES_VIEW, CustomerSupport.SALES_MANAGE);
        return support.detail(actor, support.row(actor, id));
    }
}
