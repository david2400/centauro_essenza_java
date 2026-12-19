package com.essenza.draco.modules.sales.application.services.customer;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.customer.CustomerDtos.ImportResultDto;
import com.essenza.draco.modules.sales.application.input.customer.ImportCustomersFromOrdersUseCase;
import com.essenza.draco.shared.security.RequestActor;

@Service
public class ImportCustomersFromOrdersService implements ImportCustomersFromOrdersUseCase {

    private final CustomerSupport support;

    public ImportCustomersFromOrdersService(CustomerSupport support) {
        this.support = support;
    }

    /** Registra como clientes los documentos de órdenes anteriores (idempotente). */
    @Override
    @Transactional
    public ImportResultDto importFromOrders() {
        RequestActor actor = support.actors.current().require(CustomerSupport.SALES_MANAGE);
        return new ImportResultDto(support.customers.importFromOrders(actor.companyId(), actor.userId(), support.clock.instant()));
    }
}
