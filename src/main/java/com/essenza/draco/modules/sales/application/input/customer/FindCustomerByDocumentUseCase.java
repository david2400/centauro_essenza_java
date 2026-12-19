package com.essenza.draco.modules.sales.application.input.customer;

import com.essenza.draco.modules.sales.application.dto.customer.CustomerDtos.CustomerLinkDto;

/** Cliente registrado para el documento de una orden (mismas reglas de limpieza que la orden). */
public interface FindCustomerByDocumentUseCase {

    CustomerLinkDto findByDocument(String docType, String docNumber);
}
