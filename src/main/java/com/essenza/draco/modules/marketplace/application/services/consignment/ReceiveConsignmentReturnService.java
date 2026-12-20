package com.essenza.draco.modules.marketplace.application.services.consignment;

import com.essenza.draco.modules.marketplace.application.input.consignment.ReceiveConsignmentReturnUseCase;
import java.time.Clock;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.output.repository.ConsignmentStore.NewMovement;
import com.essenza.draco.modules.marketplace.application.output.repository.ConsignmentStore.OfferRef;
import com.essenza.draco.modules.marketplace.domain.consignment.ConsignmentRules.Bin;
import com.essenza.draco.modules.marketplace.domain.consignment.ConsignmentRules.MovementKind;
import com.essenza.draco.shared.common.marketplace.ConsignmentReturns.ReturnedLine;
import com.essenza.draco.shared.exceptions.ConflictException;

/** Devolución de cliente: la mercancía vendida desde consignación vuelve al stock del vendedor. */
@Service
@Transactional(propagation = Propagation.REQUIRED)
public class ReceiveConsignmentReturnService implements ReceiveConsignmentReturnUseCase {

    private final ConsignmentSupport support;
    private final Clock clock;

    public ReceiveConsignmentReturnService(ConsignmentSupport support, Clock marketplaceClock) {
        this.support = support;
        this.clock = marketplaceClock;
    }

    public Set<Long> receiveReturn(Long orderId, Long returnCaseId, Long warehouseId, List<ReturnedLine> lines) {
        Set<Long> taken = new HashSet<>();
        if (lines == null || lines.isEmpty()) {
            return taken;
        }
        Instant now = clock.instant();
        for (ReturnedLine line : lines) {
            if (line.orderLineId() == null || line.quantity() <= 0) {
                continue;
            }
            OfferRef offer = support.store.lineOffer(line.orderLineId()).flatMap(support.store::offer).orElse(null);
            if (offer == null || !"PLATFORM".equals(offer.fulfillment())) {
                continue;
            }
            if (warehouseId == null) {
                throw new ConflictException("Indica la bodega de reingreso: la línea " + line.orderLineId()
                        + " se vendió desde consignación y vuelve al stock del vendedor.");
            }
            Bin bin = support.store.lockOrCreate(offer.companyId(), offer.sellerId(), offer.skuId(), warehouseId, now);
            int balance = support.store.addToStock(bin.stockId(), line.quantity(), now);
            support.store.insertMovement(new NewMovement(offer.companyId(), bin.stockId(), offer.sellerId(), offer.skuId(), warehouseId,
                    MovementKind.CUSTOMER_RETURN.name(), line.quantity(), balance, null, orderId, line.orderLineId(), returnCaseId,
                    null, ConsignmentSupport.SYSTEM, now));
            support.syncOffer(offer.companyId(), offer.sellerId(), offer.skuId(), line.quantity(), now);
            support.reverseProceeds(offer, line.orderLineId(), "CSG-RETURN:" + returnCaseId + ":" + line.orderLineId(), line.quantity(), now);
            taken.add(line.orderLineId());
        }
        return taken;
    }
}
