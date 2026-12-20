package com.essenza.draco.modules.marketplace.application.services.seller_proceeds;

import com.essenza.draco.modules.marketplace.application.input.seller_proceeds.ReverseProceedsSaleUseCase;
import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** Línea pagada que se cancela: reversa lo abonado, si se abonó (nunca más de lo que le queda abonado por la orden). */
@Service
@Transactional(propagation = Propagation.REQUIRED)
public class ReverseProceedsSaleService implements ReverseProceedsSaleUseCase {

    private final ProceedsSupport support;

    public ReverseProceedsSaleService(ProceedsSupport support) {
        this.support = support;
    }

    public void unsold(long offerId, long lineId) {
        com.essenza.draco.modules.marketplace.application.output.repository.ConsignmentStore.OfferRef offer = support.sellerOffer(offerId);
        if (offer == null || !support.store.ledgerKeyExists(offer.companyId(), ProceedsSupport.saleKey(lineId))) {
            return;
        }
        // Nunca más de lo que le queda abonado por la orden (p. ej. si ya hubo un reembolso por reclamo).
        support.store.lineSale(lineId).ifPresent(sale -> support.post(offer.companyId(), offer.sellerId(), ProceedsSupport.REVERSAL,
                sale.total().min(support.ledger.netSaleCredits(offer.companyId(), sale.orderId()).max(BigDecimal.ZERO)),
                ProceedsSupport.reference(sale), "MP-CANCEL:" + lineId, null, ProceedsSupport.SYSTEM, null));
    }
}
