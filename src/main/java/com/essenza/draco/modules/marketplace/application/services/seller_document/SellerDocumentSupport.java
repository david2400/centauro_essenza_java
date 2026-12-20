package com.essenza.draco.modules.marketplace.application.services.seller_document;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

import org.springframework.stereotype.Component;

import com.essenza.draco.modules.marketplace.domain.dto.SellerDtos.DocumentDto;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerStore;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerStore.DocumentRow;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerStore.SellerRow;
import com.essenza.draco.shared.exceptions.NotFoundException;
import com.essenza.draco.shared.security.RequestActor;

/** Lógica compartida de documentos: carga del vendedor/documento, tipo real, nombre seguro y huella. */
@Component
public class SellerDocumentSupport {

    public static final long MAX_BYTES = 10L * 1024 * 1024;

    private final SellerStore sellers;

    public SellerDocumentSupport(SellerStore sellers) {
        this.sellers = sellers;
    }

    public SellerRow seller(RequestActor actor, long sellerId, boolean forUpdate) {
        return sellers.find(actor.companyId(), sellerId, forUpdate)
                .orElseThrow(() -> new NotFoundException("Vendedor " + sellerId + " no encontrado."));
    }

    public DocumentRow document(RequestActor actor, long sellerId, long documentId) {
        return sellers.findDocument(actor.companyId(), sellerId, documentId)
                .orElseThrow(() -> new NotFoundException("Documento " + documentId + " no encontrado."));
    }

    /** Tipo real por las primeras bytes ("magic numbers"). */
    public static String detectType(byte[] b) {
        if (b.length >= 5 && b[0] == '%' && b[1] == 'P' && b[2] == 'D' && b[3] == 'F' && b[4] == '-') {
            return "application/pdf";
        }
        if (b.length >= 8 && (b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G') {
            return "image/png";
        }
        if (b.length >= 3 && (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF) {
            return "image/jpeg";
        }
        return null;
    }

    /** Nombre seguro para mostrar y descargar: sin rutas ni caracteres de control, con extensión real. */
    public static String safeName(String original, String contentType) {
        String base = original == null ? "" : original.replace('\\', '/');
        base = base.substring(base.lastIndexOf('/') + 1);
        base = base.replaceAll("[\\p{Cntrl}\"<>|:*?]", "").trim();
        int dot = base.lastIndexOf('.');
        String stem = dot >= 0 ? base.substring(0, dot) : base;
        if (stem.isBlank()) {
            stem = "documento";
        }
        if (stem.length() > 150) {
            stem = stem.substring(0, 150);
        }
        String ext = switch (contentType) {
            case "application/pdf" -> ".pdf";
            case "image/png" -> ".png";
            default -> ".jpg";
        };
        return stem + ext;
    }

    public static String sha256(byte[] content) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(content));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }

    public static DocumentDto toDto(DocumentRow d) {
        return new DocumentDto(d.id(), d.kind().name(), d.fileName(), d.contentType(), d.sizeBytes(), d.review().name(),
                d.reviewNote(), d.reviewedAt(), d.reviewedBy(), d.supersededAt() != null, d.uploadedAt(), d.uploadedBy());
    }
}
