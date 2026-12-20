package com.essenza.draco.modules.marketplace.application.services.offer_stock;

import com.essenza.draco.modules.marketplace.application.input.offer_stock.ReleaseOfferOrderUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.domain.offer.OfferReservation.Operation;

/** Libera las reservas del pedido no pagado (cancelado o vencido) devolviendo el stock. */
@Service
@Transactional
public class ReleaseOfferOrderService implements ReleaseOfferOrderUseCase {

    private final OfferStockSupport support;

    public ReleaseOfferOrderService(OfferStockSupport support) {
        this.support = support;
    }

    public void releaseOrder(Long orderId, boolean expired) {
        support.apply(orderId, expired ? Operation.EXPIRE : Operation.RELEASE);
    }
}
