package com.essenza.draco.modules.sales.application.output.storefront;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/** Mensajes de la compra ({@code order_messages}) y los subpedidos a los que pertenecen. */
public interface StorefrontSupportStore {

    /** Subpedidos de la compra, en orden. {@code external}: de un vendedor externo. */
    List<SubOrderRef> subOrders(long purchaseId);

    /** Subpedido de la empresa, para el panel. */
    Optional<SubOrderRef> subOrder(long companyId, long orderId);

    long addMessage(long companyId, long orderId, String author, String authorName, String body, Instant at);

    long countMessages(long orderId);

    /** Mensajes de esas órdenes, del más viejo al más nuevo. */
    List<MessageRow> messages(Collection<Long> orderIds);

    /** Conversaciones de la empresa, la más reciente primero; {@code awaiting}: solo las que esperan respuesta. */
    ThreadPage threads(long companyId, boolean awaiting, int offset, int limit);

    Optional<ThreadRow> thread(long companyId, long orderId);

    record SubOrderRef(long orderId, String orderNumber, String state, boolean external) {
    }

    record MessageRow(long id, long orderId, String author, String authorName, String body, Instant createdAt) {
    }

    record ThreadRow(long orderId, String orderNumber, String purchaseNumber, String sellerName, String customerName,
                     String lastAuthor, String lastMessage, Instant lastAt, long messages) {
    }

    record ThreadPage(List<ThreadRow> rows, long total) {
    }
}
