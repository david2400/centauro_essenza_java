package com.essenza.draco.modules.marketplace.application.services.consignment;

import com.essenza.draco.modules.marketplace.application.input.consignment.ReverseConsignmentSaleUseCase;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.output.repository.ConsignmentStore.NewMovement;
import com.essenza.draco.modules.marketplace.application.output.repository.ConsignmentStore.OfferRef;
import com.essenza.draco.modules.marketplace.domain.consignment.ConsignmentRules.Bin;
import com.essenza.draco.modules.marketplace.domain.consignment.ConsignmentRules.MovementKind;
import com.essenza.draco.shared.exceptions.ConflictException;

/** Cancelar una venta pagada: repone lo vendido en las mismas bodegas (dentro de la transacción del pedido). */
@Service
@Transactional(propagation = Propagation.REQUIRED)
public class ReverseConsignmentSaleService implements ReverseConsignmentSaleUseCase {

    private final ConsignmentSupport support;
    private final Clock clock;

    public ReverseConsignmentSaleService(ConsignmentSupport support, Clock marketplaceClock) {
        this.support = support;
        this.clock = marketplaceClock;
    }

    public void unsold(long offerId, long orderId, long lineId) {
        OfferRef offer = support.store.offer(offerId).orElse(null);
        if (offer == null || !"PLATFORM".equals(offer.fulfillment())) {
            return;
        }
        Instant now = clock.instant();
        List<Bin> bins = support.store.lockBins(offer.companyId(), offer.sellerId(), offer.skuId());
        for (Map.Entry<Long, Integer> sold : support.store.soldByStock(lineId).entrySet()) {
            if (sold.getValue() <= 0) {
                continue;
            }
            long warehouseId = bins.stream().filter(b -> b.stockId() == sold.getKey()).map(Bin::warehouseId).findFirst()
                    .orElseThrow(() -> new ConflictException("No se encontró el saldo " + sold.getKey() + " de consignación."));
            int balance = support.store.addToStock(sold.getKey(), sold.getValue(), now);
            support.store.insertMovement(new NewMovement(offer.companyId(), sold.getKey(), offer.sellerId(), offer.skuId(), warehouseId,
                    MovementKind.SALE_CANCEL.name(), sold.getValue(), balance, null, orderId, lineId, null, null,
                    ConsignmentSupport.SYSTEM, now));
        }
        support.reverseProceeds(offer, lineId, "CSG-CANCEL:" + lineId, null, now);
    }
}
