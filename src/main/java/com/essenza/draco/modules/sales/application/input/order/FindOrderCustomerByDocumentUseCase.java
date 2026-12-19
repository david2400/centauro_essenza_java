package com.essenza.draco.modules.sales.application.input.order;

import com.essenza.draco.modules.sales.application.dto.order.CustomerByDocumentDto;

/** Cliente por documento: usuario de la empresa en el registro central (access_control) más su última orden. */
public interface FindOrderCustomerByDocumentUseCase {

    CustomerByDocumentDto customerByDocument(String docType, String docNumber, Long companyId);
}
