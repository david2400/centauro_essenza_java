package com.essenza.draco.modules.marketplace.application.input.seller_document;

import com.essenza.draco.modules.marketplace.application.dto.SellerDtos.DocumentDto;
import com.essenza.draco.modules.marketplace.application.dto.SellerDtos.ReviewDocumentRequest;

/** Acepta o rechaza un documento (nota obligatoria al rechazar). */
public interface ReviewSellerDocumentUseCase {

    DocumentDto review(long sellerId, long documentId, ReviewDocumentRequest request);
}
