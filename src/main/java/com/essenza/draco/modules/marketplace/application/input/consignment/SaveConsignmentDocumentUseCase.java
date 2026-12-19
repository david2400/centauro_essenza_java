package com.essenza.draco.modules.marketplace.application.input.consignment;

import com.essenza.draco.modules.marketplace.application.dto.ConsignmentDtos.DocumentDto;
import com.essenza.draco.modules.marketplace.application.dto.ConsignmentDtos.SaveDocumentRequest;

/** Recepción de mercancía del vendedor o devolución al vendedor. */
public interface SaveConsignmentDocumentUseCase {

    DocumentDto saveDocument(SaveDocumentRequest request);
}
