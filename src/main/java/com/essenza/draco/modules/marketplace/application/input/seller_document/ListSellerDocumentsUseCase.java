package com.essenza.draco.modules.marketplace.application.input.seller_document;

import java.util.List;

import com.essenza.draco.modules.marketplace.application.dto.SellerDtos.DocumentDto;

/** Documentos vigentes del vendedor; opcionalmente también los reemplazados. */
public interface ListSellerDocumentsUseCase {

    List<DocumentDto> list(long sellerId, boolean includeSuperseded);
}
