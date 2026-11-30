package com.essenza.draco.shared.common.marketplace;

import java.util.Optional;

/**
 * Contrato entre ventas y marketplace para que el comprador reclame desde la tienda en línea un subpedido de un
 * vendedor externo (la venta propia se atiende con devoluciones). El reclamo sigue el flujo de disputas del panel:
 * el vendedor responde en su plazo y la tienda decide. Lo implementa el marketplace.
 */
public interface BuyerClaims {

    /** ¿Se puede reclamar una orden en este estado? (pagada, en preparación, despachada o entregada). */
    boolean claimable(String orderState);

    /** El reclamo abierto de la orden o, si no hay, el último. */
    Optional<Claim> latest(long companyId, long orderId);

    /**
     * Abre el reclamo a nombre del comprador. {@code reason}: NOT_RECEIVED, DEFECTIVE, NOT_AS_DESCRIBED, WRONG_ITEM u OTHER.
     *
     * @throws com.essenza.draco.modules.marketplace.domain.MarketplaceRuleViolation si no se puede reclamar
     * @throws com.essenza.draco.shared.exceptions.ConflictException si ya hay uno abierto
     */
    Claim open(long companyId, long orderId, String reason, String description);

    /** {@code status}: OPEN, SELLER_RESPONDED, RESOLVED_BUYER, RESOLVED_SELLER o CANCELLED. */
    record Claim(String number, String status) {

        public boolean open() {
            return "OPEN".equals(status) || "SELLER_RESPONDED".equals(status);
        }
    }
}
