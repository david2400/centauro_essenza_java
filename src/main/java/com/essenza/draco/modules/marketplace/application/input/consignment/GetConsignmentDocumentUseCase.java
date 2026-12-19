package com.essenza.draco.modules.marketplace.application.input.consignment;

import com.essenza.draco.modules.marketplace.application.dto.ConsignmentDtos.DocumentDto;

/** Documento de consignación con sus líneas. */
public interface GetConsignmentDocumentUseCase {

    DocumentDto document(long id);
}
