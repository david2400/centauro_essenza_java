package com.essenza.draco.modules.marketplace.application.input.consignment;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.essenza.draco.modules.marketplace.application.dto.ConsignmentDtos.DocumentDto;

/** Documentos de consignación con paginado en servidor. */
public interface SearchConsignmentDocumentsUseCase {

    Page<DocumentDto> documents(Long sellerId, String kind, Pageable pageable);
}
