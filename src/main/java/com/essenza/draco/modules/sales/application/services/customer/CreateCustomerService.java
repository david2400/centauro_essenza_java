package com.essenza.draco.modules.sales.application.services.customer;

import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.customer.CustomerDtos.CustomerDetailDto;
import com.essenza.draco.modules.sales.application.dto.customer.CustomerDtos.SaveCustomerRequest;
import com.essenza.draco.modules.sales.application.input.customer.CreateCustomerUseCase;
import com.essenza.draco.modules.sales.domain.model.customer.CustomerProfile;
import com.essenza.draco.shared.security.RequestActor;

@Service
public class CreateCustomerService implements CreateCustomerUseCase {

    private final CustomerSupport support;

    public CreateCustomerService(CustomerSupport support) {
        this.support = support;
    }

    @Override
    @Transactional
    public CustomerDetailDto create(SaveCustomerRequest request) {
        RequestActor actor = support.actors.current().require(CustomerSupport.SALES_MANAGE);
        Instant now = support.clock.instant();
        CustomerProfile profile = support.profile(request, null, now);
        long id = support.customers.insert(actor.companyId(), profile, "PANEL", actor.userId(), now);
        return support.detail(actor, support.row(actor, id));
    }
}
