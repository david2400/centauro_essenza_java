package com.essenza.draco.modules.marketplace.application.services.offer_stock;

import com.essenza.draco.modules.marketplace.application.input.offer_stock.CommitOfferOrderUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.domain.offer.OfferReservation.Operation;

/** Confirma las reservas del pedido al pagar: descuenta la consignación o abona lo cobrado. */
@Service
@Transactional
public class CommitOfferOrderService implements CommitOfferOrderUseCase {

    private final OfferStockSupport support;

    public CommitOfferOrderService(OfferStockSupport support) {
        this.support = support;
    }

    public void commitOrder(Long orderId) {
        support.apply(orderId, Operation.COMMIT);
    }
}
