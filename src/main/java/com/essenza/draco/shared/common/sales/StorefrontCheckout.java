package com.essenza.draco.shared.common.sales;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Contrato entre ventas y otros módulos que venden por la tienda en línea (p. ej. reservas de servicios): la compra pasa
 * por el mismo límite de intentos, validación del comprador, medio de pago, enlace privado y link de pago que el
 * carrito. Lo implementa ventas.
 */
public interface StorefrontCheckout {

    /** Empresa de la tienda pública (404 si la tienda está apagada). */
    long storeCompany();

    /** Compra del enlace privado del pedido (404 si no es de la tienda). */
    long purchaseFor(String token, String clientKey);

    /**
     * Compra de un SKU propio con retiro en una sede (sin envío).
     *
     * @throws com.essenza.draco.shared.exceptions.ConflictException si hay demasiados intentos
     */
    Placed pickupOrder(PickupOrder order, String clientKey);

    record Buyer(String name, String docType, String docNumber, String email, String phone) {
    }

    /** {@code deliveryNote}: lo que ve la sede (p. ej. la hora de la cita); {@code customerNotes}: lo que escribió el comprador. */
    record PickupOrder(Buyer buyer, Boolean acceptTerms, Long paymentMethodId, long skuId, long storeId, LocalDate promisedDate,
                       String deliveryNote, String customerNotes) {
    }

    /** {@code token}: enlace privado del pedido; {@code orderId}: el subpedido de la tienda. */
    record Placed(String token, String purchaseNumber, BigDecimal total, String checkoutUrl, long purchaseId, long orderId,
                  String customerName) {
    }
}
