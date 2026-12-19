package com.essenza.draco.modules.marketplace.application.service.consignment;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.dto.ConsignmentDtos.DocumentDto;
import com.essenza.draco.modules.marketplace.application.input.consignment.SearchConsignmentDocumentsUseCase;
import com.essenza.draco.modules.marketplace.domain.consignment.ConsignmentRules.DocumentKind;

/** Documentos de consignación con paginado en servidor. */
@Service
public class SearchConsignmentDocumentsService implements SearchConsignmentDocumentsUseCase {

    private final ConsignmentSupport support;

    public SearchConsignmentDocumentsService(ConsignmentSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DocumentDto> documents(Long sellerId, String kind, Pageable pageable) {
        String k = kind == null || kind.isBlank() ? null : DocumentKind.parse(kind).name();
        return support.store.documents(support.view().companyId(), sellerId, k, pageable);
    }
}
