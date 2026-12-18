package com.essenza.draco.modules.marketplace.application.input.seller_document;

import com.essenza.draco.modules.marketplace.application.dto.SellerDtos.DocumentFile;

/** Abre el archivo para descargar. Requiere permiso y queda auditado. */
public interface DownloadSellerDocumentUseCase {

    DocumentFile download(long sellerId, long documentId);
}
