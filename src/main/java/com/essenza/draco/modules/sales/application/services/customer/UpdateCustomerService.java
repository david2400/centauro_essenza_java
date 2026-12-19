package com.essenza.draco.modules.sales.application.services.customer;

import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.customer.CustomerDtos.CustomerDetailDto;
import com.essenza.draco.modules.sales.application.dto.customer.CustomerDtos.SaveCustomerRequest;
import com.essenza.draco.modules.sales.application.input.customer.UpdateCustomerUseCase;
import com.essenza.draco.modules.sales.application.output.repository.CustomerRegistry.CustomerRow;
import com.essenza.draco.modules.sales.domain.model.customer.CustomerProfile;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.security.RequestActor;

@Service
public class UpdateCustomerService implements UpdateCustomerUseCase {

    private final CustomerSupport support;

    public UpdateCustomerService(CustomerSupport support) {
        this.support = support;
    }

    @Override
    @Transactional
    public CustomerDetailDto update(long id, SaveCustomerRequest request) {
        RequestActor actor = support.actors.current().require(CustomerSupport.SALES_MANAGE);
        CustomerRow current = support.row(actor, id);
        if (request.lockVersion() == null) {
            throw new IllegalArgumentException("Falta lock_version.");
        }
        Instant now = support.clock.instant();
        CustomerProfile profile = support.profile(request, current, now);
        if (!support.customers.update(actor.companyId(), id, request.lockVersion(), profile, actor.userId(), now)) {
            throw new ConflictException("Otra persona modificó el cliente. Recarga para ver los cambios.");
        }
        return support.detail(actor, support.row(actor, id));
    }
}
