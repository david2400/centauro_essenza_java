package com.essenza.draco.modules.marketplace.application.services.offer_stock;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.essenza.draco.modules.marketplace.application.input.offer_stock.CommitOfferOrderUseCase;
import com.essenza.draco.modules.marketplace.application.input.offer_stock.FindOfferReservationsUseCase;
import com.essenza.draco.modules.marketplace.application.input.offer_stock.FindOwnSellerUseCase;
import com.essenza.draco.modules.marketplace.application.input.offer_stock.FindSaleOffersUseCase;
import com.essenza.draco.modules.marketplace.application.input.offer_stock.LockOfferForSaleUseCase;
import com.essenza.draco.modules.marketplace.application.input.offer_stock.ReleaseOfferOrderUseCase;
import com.essenza.draco.modules.marketplace.application.input.offer_stock.ReserveOfferLineUseCase;
import com.essenza.draco.modules.marketplace.application.input.offer_stock.RestockOfferOrderUseCase;
import com.essenza.draco.shared.common.marketplace.OfferStock;

/** Adaptador del contrato con ventas: stock y reservas de ofertas de vendedores externos. */
@Component
public class OfferStockService implements OfferStock {

    private final LockOfferForSaleUseCase lockForSale;
    private final FindSaleOffersUseCase saleOffers;
    private final FindOwnSellerUseCase ownSeller;
    private final ReserveOfferLineUseCase reserveLine;
    private final CommitOfferOrderUseCase commitOrder;
    private final ReleaseOfferOrderUseCase releaseOrder;
    private final RestockOfferOrderUseCase restockOrder;
    private final FindOfferReservationsUseCase reservations;

    public OfferStockService(LockOfferForSaleUseCase lockForSale, FindSaleOffersUseCase saleOffers,
                             FindOwnSellerUseCase ownSeller, ReserveOfferLineUseCase reserveLine,
                             CommitOfferOrderUseCase commitOrder, ReleaseOfferOrderUseCase releaseOrder,
                             RestockOfferOrderUseCase restockOrder, FindOfferReservationsUseCase reservations) {
        this.lockForSale = lockForSale;
        this.saleOffers = saleOffers;
        this.ownSeller = ownSeller;
        this.reserveLine = reserveLine;
        this.commitOrder = commitOrder;
        this.releaseOrder = releaseOrder;
        this.restockOrder = restockOrder;
        this.reservations = reservations;
    }

    @Override
    public OfferQuote lockForSale(long companyId, Long offerId) {
        return lockForSale.lockForSale(companyId, offerId);
    }

    @Override
    public List<OfferQuote> forSale(long companyId, Long skuId) {
        return saleOffers.forSale(companyId, skuId);
    }

    @Override
    public Optional<SellerRef> ownSeller(long companyId) {
        return ownSeller.ownSeller(companyId);
    }

    @Override
    public void reserveLine(long companyId, Long offerId, Long orderId, Long lineId, int quantity) {
        reserveLine.reserveLine(companyId, offerId, orderId, lineId, quantity);
    }

    @Override
    public void commitOrder(Long orderId) {
        commitOrder.commitOrder(orderId);
    }

    @Override
    public void releaseOrder(Long orderId, boolean expired) {
        releaseOrder.releaseOrder(orderId, expired);
    }

    @Override
    public void restockOrder(Long orderId) {
        restockOrder.restockOrder(orderId);
    }

    @Override
    public List<Reservation> reservations(Long orderId) {
        return reservations.reservations(orderId);
    }
}
