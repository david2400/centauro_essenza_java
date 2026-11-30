package com.essenza.draco.modules.sales.application.dto.storefront;

import java.time.Instant;
import java.util.List;

/** Ayuda con la compra en la tienda en línea: mensajes por subpedido y reclamos (JSON en snake_case). */
public final class StorefrontSupportDtos {

    private StorefrontSupportDtos() {
    }

    /** {@code author}: BUYER o STORE. Al comprador nunca se le dice qué persona de la tienda respondió. */
    public record OrderMessageDto(long id, String author, String body, Instant createdAt) {
    }

    public record ClaimDto(String number, String status) {
    }

    /** {@code canClaim}: subpedido de un vendedor externo, pagado y sin reclamo abierto. */
    public record SubOrderSupportDto(String orderNumber, List<OrderMessageDto> messages, ClaimDto claim, boolean canClaim) {
    }

    public record OrderSupportDto(List<SubOrderSupportDto> subOrders) {
    }

    public record OrderMessageRequest(String orderNumber, String message) {
    }

    /** {@code reason}: NOT_RECEIVED, DEFECTIVE, NOT_AS_DESCRIBED, WRONG_ITEM u OTHER. */
    public record OrderClaimRequest(String orderNumber, String reason, String description) {
    }

    // ── Panel ─────────────────────────────────────────────────────────────

    /** Conversación de un subpedido en la bandeja del panel. {@code awaitingReply}: el último mensaje es del comprador. */
    public record SupportThreadDto(long orderId, String orderNumber, String purchaseNumber, String sellerName, String customerName,
                                   String lastAuthor, String lastMessage, Instant lastAt, long messages, boolean awaitingReply) {
    }

    public record PanelMessageDto(long id, String author, String authorName, String body, Instant createdAt) {
    }

    public record PanelThreadDto(SupportThreadDto summary, List<PanelMessageDto> messages) {
    }

    public record ReplyRequest(String message) {
    }
}
