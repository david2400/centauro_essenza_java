package com.essenza.draco.modules.marketplace.application.service;

import java.time.Clock;
import java.util.List;

import com.essenza.draco.modules.marketplace.application.dto.SellerDtos.DocumentDto;
import com.essenza.draco.modules.marketplace.application.dto.SellerDtos.DocumentFile;
import com.essenza.draco.modules.marketplace.application.dto.SellerDtos.ReviewDocumentRequest;
import com.essenza.draco.modules.marketplace.application.port.DocumentStorage;
import com.essenza.draco.modules.marketplace.application.port.SellerStore;
import com.essenza.draco.modules.marketplace.application.port.SellerStore.DocumentRow;
import com.essenza.draco.modules.marketplace.application.service.seller_document.DownloadSellerDocumentService;
import com.essenza.draco.modules.marketplace.application.service.seller_document.ListSellerDocumentsService;
import com.essenza.draco.modules.marketplace.application.service.seller_document.ReviewSellerDocumentService;
import com.essenza.draco.modules.marketplace.application.service.seller_document.SellerDocumentSupport;
import com.essenza.draco.modules.marketplace.application.service.seller_document.UploadSellerDocumentService;
import com.essenza.draco.shared.security.ActorProvider;

/**
 * Documentos de soporte del vendedor.
 *
 * <p>Fachada de compatibilidad para las pruebas de integración: compone los servicios por
 * operación de {@code service.seller_document}. En producción los controladores usan las
 * interfaces de {@code input.seller_document}.</p>
 */
public class SellerDocumentService {

    public static final long MAX_BYTES = SellerDocumentSupport.MAX_BYTES;

    private final ListSellerDocumentsService listService;
    private final UploadSellerDocumentService uploadService;
    private final ReviewSellerDocumentService reviewService;
    private final DownloadSellerDocumentService downloadService;

    public SellerDocumentService(SellerStore sellers, DocumentStorage storage, ActorProvider actors, Clock marketplaceClock) {
        SellerDocumentSupport support = new SellerDocumentSupport(sellers);
        this.listService = new ListSellerDocumentsService(sellers, actors, support);
        this.uploadService = new UploadSellerDocumentService(sellers, storage, actors, marketplaceClock, support);
        this.reviewService = new ReviewSellerDocumentService(sellers, actors, marketplaceClock, support);
        this.downloadService = new DownloadSellerDocumentService(sellers, storage, actors, marketplaceClock, support);
    }

    public List<DocumentDto> list(long sellerId, boolean includeSuperseded) {
        return listService.list(sellerId, includeSuperseded);
    }

    public DocumentDto upload(long sellerId, String kindValue, String originalName, byte[] content) {
        return uploadService.upload(sellerId, kindValue, originalName, content);
    }

    public DocumentDto review(long sellerId, long documentId, ReviewDocumentRequest request) {
        return reviewService.review(sellerId, documentId, request);
    }

    /** Abre el archivo para descargar. Se audita quién lo vio. */
    public DocumentFile download(long sellerId, long documentId) {
        return downloadService.download(sellerId, documentId);
    }

    static String detectType(byte[] b) {
        return SellerDocumentSupport.detectType(b);
    }

    static String safeName(String original, String contentType) {
        return SellerDocumentSupport.safeName(original, contentType);
    }

    static String sha256(byte[] content) {
        return SellerDocumentSupport.sha256(content);
    }

    static DocumentDto toDto(DocumentRow d) {
        return SellerDocumentSupport.toDto(d);
    }
}
