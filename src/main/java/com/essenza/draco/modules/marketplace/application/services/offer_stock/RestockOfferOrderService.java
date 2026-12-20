package com.essenza.draco.modules.marketplace.application.services.offer_stock;

import com.essenza.draco.modules.marketplace.application.input.offer_stock.RestockOfferOrderUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.domain.offer.OfferReservation.Operation;

/** Reingresa el stock al cancelar un pedido pagado y reversa consignación y abonos. */
@Service
@Transactional
public class RestockOfferOrderService implements RestockOfferOrderUseCase {

    private final OfferStockSupport support;

    public RestockOfferOrderService(OfferStockSupport support) {
        this.support = support;
    }

    public void restockOrder(Long orderId) {
        support.apply(orderId, Operation.RESTOCK);
    }
}
