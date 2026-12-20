package com.essenza.draco.modules.marketplace.application.services.seller_proceeds;

import com.essenza.draco.modules.marketplace.application.input.seller_proceeds.RecordProceedsSaleUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** Línea pagada: la tienda le debe al vendedor lo que pagó el comprador (dentro de la transacción del pago). */
@Service
@Transactional(propagation = Propagation.REQUIRED)
public class RecordProceedsSaleService implements RecordProceedsSaleUseCase {

    private final ProceedsSupport support;

    public RecordProceedsSaleService(ProceedsSupport support) {
        this.support = support;
    }

    public void sold(long offerId, long lineId) {
        if (!support.storeCollects) {
            return;
        }
        com.essenza.draco.modules.marketplace.application.output.repository.ConsignmentStore.OfferRef offer = support.sellerOffer(offerId);
        if (offer == null) {
            return;
        }
        support.store.lineSale(lineId).ifPresent(sale -> support.post(offer.companyId(), offer.sellerId(), ProceedsSupport.SALE,
                sale.total().negate(), ProceedsSupport.reference(sale), ProceedsSupport.saleKey(lineId), null,
                ProceedsSupport.SYSTEM, null));
    }
}
