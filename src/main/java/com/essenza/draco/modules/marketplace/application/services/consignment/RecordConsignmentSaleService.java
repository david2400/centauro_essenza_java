package com.essenza.draco.modules.marketplace.application.services.consignment;

import com.essenza.draco.modules.marketplace.application.input.consignment.RecordConsignmentSaleUseCase;
import java.time.Clock;
import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.output.repository.ConsignmentStore;
import com.essenza.draco.modules.marketplace.application.output.repository.ConsignmentStore.NewMovement;
import com.essenza.draco.modules.marketplace.application.output.repository.ConsignmentStore.OfferRef;
import com.essenza.draco.modules.marketplace.domain.consignment.ConsignmentRules;
import com.essenza.draco.modules.marketplace.domain.consignment.ConsignmentRules.Bin;
import com.essenza.draco.modules.marketplace.domain.consignment.ConsignmentRules.MovementKind;
import com.essenza.draco.modules.marketplace.domain.consignment.ConsignmentRules.Pick;

/** Pagar: descuenta el saldo físico si la oferta despacha desde la plataforma (dentro de la transacción del pedido). */
@Service
@Transactional(propagation = Propagation.REQUIRED)
public class RecordConsignmentSaleService implements RecordConsignmentSaleUseCase {

    private final ConsignmentSupport support;
    private final Clock clock;

    public RecordConsignmentSaleService(ConsignmentSupport support, Clock marketplaceClock) {
        this.support = support;
        this.clock = marketplaceClock;
    }

    public void sold(long offerId, long orderId, long lineId, int quantity) {
        OfferRef offer = support.store.offer(offerId).orElse(null);
        if (offer == null || !"PLATFORM".equals(offer.fulfillment())) {
            return;
        }
        Instant now = clock.instant();
        List<Bin> bins = support.store.lockBins(offer.companyId(), offer.sellerId(), offer.skuId());
        for (Pick pick : ConsignmentRules.allocate(bins, quantity)) {
            int balance = support.store.addToStock(pick.stockId(), -pick.quantity(), now);
            support.store.insertMovement(new NewMovement(offer.companyId(), pick.stockId(), offer.sellerId(), offer.skuId(),
                    pick.warehouseId(), MovementKind.SALE.name(), -pick.quantity(), balance, null, orderId, lineId, null, null,
                    ConsignmentSupport.SYSTEM, now));
        }
        // La tienda cobró: le debe al vendedor lo que pagó el comprador por la línea (la comisión va aparte).
        support.store.lineSale(lineId).filter(ConsignmentStore.LineSale::storeCollects).ifPresent(sale ->
                support.postProceeds(offer, sale, ConsignmentSupport.saleKey(lineId), "CONSIGNMENT_SALE", sale.total().negate(), now));
    }
}
