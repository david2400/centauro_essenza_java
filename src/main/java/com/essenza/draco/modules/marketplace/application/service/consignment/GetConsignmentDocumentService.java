package com.essenza.draco.modules.marketplace.application.service.consignment;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.dto.ConsignmentDtos.DocumentDto;
import com.essenza.draco.modules.marketplace.application.input.consignment.GetConsignmentDocumentUseCase;

/** Documento de consignación con sus líneas. */
@Service
public class GetConsignmentDocumentService implements GetConsignmentDocumentUseCase {

    private final ConsignmentSupport support;

    public GetConsignmentDocumentService(ConsignmentSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public DocumentDto document(long id) {
        return support.document(support.view(), id);
    }
}
