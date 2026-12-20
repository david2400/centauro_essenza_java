package com.essenza.draco.modules.marketplace.application.services.offer_stock;

import com.essenza.draco.modules.marketplace.application.input.offer_stock.LockOfferForSaleUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.output.repository.OfferSaleStore;
import com.essenza.draco.modules.marketplace.application.output.repository.OfferSaleStore.SaleOffer;
import com.essenza.draco.shared.common.marketplace.OfferStock.OfferQuote;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.exceptions.NotFoundException;

/** Bloquea la oferta para venderla: externa, de vendedor aprobado y activa. */
@Service
@Transactional
public class LockOfferForSaleService implements LockOfferForSaleUseCase {

    private final OfferSaleStore store;

    public LockOfferForSaleService(OfferSaleStore store) {
        this.store = store;
    }

    public OfferQuote lockForSale(long companyId, Long offerId) {
        if (offerId == null) {
            throw new IllegalArgumentException("Indica la oferta.");
        }
        SaleOffer offer = store.lockForSale(companyId, offerId)
                .orElseThrow(() -> new NotFoundException("No se encontró la oferta " + offerId + "."));
        String seller = offer.seller().name();
        if (!"EXTERNAL".equals(offer.seller().kind())) {
            throw new ConflictException("La oferta " + offerId + " no es de un vendedor externo.");
        }
        if (!"APPROVED".equals(offer.seller().status())) {
            throw new ConflictException("El vendedor " + seller + " no está aprobado: su oferta no se puede vender.");
        }
        if (!"ACTIVE".equals(offer.status())) {
            throw new ConflictException("La oferta de " + seller + " no está activa.");
        }
        return OfferStockSupport.quote(offer);
    }
}
