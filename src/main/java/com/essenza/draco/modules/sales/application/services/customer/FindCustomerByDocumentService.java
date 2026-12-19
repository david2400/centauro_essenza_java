package com.essenza.draco.modules.sales.application.services.customer;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.customer.CustomerDtos.CustomerLinkDto;
import com.essenza.draco.modules.sales.application.input.customer.FindCustomerByDocumentUseCase;
import com.essenza.draco.shared.security.RequestActor;

@Service
public class FindCustomerByDocumentService implements FindCustomerByDocumentUseCase {

    private final CustomerSupport support;

    public FindCustomerByDocumentService(CustomerSupport support) {
        this.support = support;
    }

    /** Cliente registrado para el documento de una orden (mismas reglas de limpieza que la orden). */
    @Override
    @Transactional(readOnly = true)
    public CustomerLinkDto findByDocument(String docType, String docNumber) {
        RequestActor actor = support.actors.current().requireAny(CustomerSupport.SALES_VIEW, CustomerSupport.SALES_MANAGE);
        String number = docNumber == null ? null : docNumber.trim().replace(" ", "").replace(".", "");
        if (number == null || number.isEmpty()) {
            return new CustomerLinkDto(null, null, null);
        }
        String type = docType == null || docType.isBlank() ? "CC" : docType.trim().toUpperCase(java.util.Locale.ROOT);
        return new CustomerLinkDto(support.customers.findIdByDocument(actor.companyId(), type, number).orElse(null), type, number);
    }
}
