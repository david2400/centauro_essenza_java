package com.essenza.draco.modules.marketplace.application.services.offer_stock;

import com.essenza.draco.modules.marketplace.application.input.offer_stock.ReserveOfferLineUseCase;
import java.time.Clock;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.output.repository.OfferSaleStore;
import com.essenza.draco.shared.common.marketplace.OfferStock.OfferQuote;
import com.essenza.draco.shared.exceptions.ConflictException;

/** Reserva unidades de la oferta para una línea del pedido, dentro de su transacción. */
@Service
@Transactional
public class ReserveOfferLineService implements ReserveOfferLineUseCase {

    private final OfferSaleStore store;
    private final Clock clock;
    private final LockOfferForSaleService lockForSale;

    public ReserveOfferLineService(OfferSaleStore store, Clock marketplaceClock, LockOfferForSaleService lockForSale) {
        this.store = store;
        this.clock = marketplaceClock;
        this.lockForSale = lockForSale;
    }

    public void reserveLine(long companyId, Long offerId, Long orderId, Long lineId, int quantity) {
        if (quantity < 1) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
        }
        OfferQuote offer = lockForSale.lockForSale(companyId, offerId);
        if (!store.decrement(companyId, offerId, quantity, clock.instant())) {
            throw new ConflictException("Solo quedan " + offer.availableQuantity() + " unidades en la oferta de "
                    + offer.sellerName() + ".");
        }
        store.insertReservation(companyId, offerId, orderId, lineId, quantity, clock.instant());
    }
}
