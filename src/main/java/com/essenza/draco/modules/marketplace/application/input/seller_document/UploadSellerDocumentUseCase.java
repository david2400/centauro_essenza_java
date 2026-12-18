package com.essenza.draco.modules.marketplace.application.input.seller_document;

import com.essenza.draco.modules.marketplace.application.dto.SellerDtos.DocumentDto;

/** Sube un documento PDF, PNG o JPG (máx. 10 MB) y reemplaza el vigente del mismo tipo. */
public interface UploadSellerDocumentUseCase {

    DocumentDto upload(long sellerId, String kindValue, String originalName, byte[] content);
}
