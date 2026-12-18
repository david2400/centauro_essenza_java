package com.essenza.draco.modules.marketplace.application.service;

import java.time.Clock;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.essenza.draco.modules.marketplace.application.port.OfferSaleStore;
import com.essenza.draco.modules.marketplace.application.service.offer_stock.CommitOfferOrderService;
import com.essenza.draco.modules.marketplace.application.service.offer_stock.FindOfferReservationsService;
import com.essenza.draco.modules.marketplace.application.service.offer_stock.FindOwnSellerService;
import com.essenza.draco.modules.marketplace.application.service.offer_stock.FindSaleOffersService;
import com.essenza.draco.modules.marketplace.application.service.offer_stock.LockOfferForSaleService;
import com.essenza.draco.modules.marketplace.application.service.offer_stock.OfferStockSupport;
import com.essenza.draco.modules.marketplace.application.service.offer_stock.ReleaseOfferOrderService;
import com.essenza.draco.modules.marketplace.application.service.offer_stock.ReserveOfferLineService;
import com.essenza.draco.modules.marketplace.application.service.offer_stock.RestockOfferOrderService;
import com.essenza.draco.shared.common.marketplace.OfferStock;

/**
 * Implementa {@link OfferStock} para ventas. La empresa siempre llega del actor ya validado en
 * ventas; las reservas guardan su empresa y las operaciones posteriores (pagar, cancelar, vencer)
 * solo tocan las reservas de ese pedido.
 *
 * <p>Fachada del SPI: en producción delega en los servicios por operación de
 * {@code service.offer_stock} (transaccionales); los constructores con dependencias crudas
 * componen esos servicios manualmente para las pruebas de integración.</p>
 */
@Service
public class OfferStockService implements OfferStock {

    private final LockOfferForSaleService lockForSaleService;
    private final FindSaleOffersService findSaleOffersService;
    private final FindOwnSellerService findOwnSellerService;
    private final ReserveOfferLineService reserveLineService;
    private final CommitOfferOrderService commitOrderService;
    private final ReleaseOfferOrderService releaseOrderService;
    private final RestockOfferOrderService restockOrderService;
    private final FindOfferReservationsService findReservationsService;

    /** Para pruebas sin consignación. */
    public OfferStockService(OfferSaleStore store, Clock marketplaceClock) {
        this(store, marketplaceClock, null, null);
    }

    /** Para pruebas sin abonos de lo cobrado por la tienda. */
    public OfferStockService(OfferSaleStore store, Clock marketplaceClock, ConsignmentService consignment) {
        this(store, marketplaceClock, consignment, null);
    }

    public OfferStockService(OfferSaleStore store, Clock marketplaceClock, ConsignmentService consignment,
                             SellerProceedsService proceeds) {
        this(new LockOfferForSaleService(store), new FindSaleOffersService(store), new FindOwnSellerService(store),
                new ReserveOfferLineService(store, marketplaceClock, new LockOfferForSaleService(store)),
                new CommitOfferOrderService(new OfferStockSupport(store, marketplaceClock, consignment, proceeds)),
                new ReleaseOfferOrderService(new OfferStockSupport(store, marketplaceClock, consignment, proceeds)),
                new RestockOfferOrderService(new OfferStockSupport(store, marketplaceClock, consignment, proceeds)),
                new FindOfferReservationsService(store));
    }

    @Autowired
    public OfferStockService(LockOfferForSaleService lockForSaleService, FindSaleOffersService findSaleOffersService,
                             FindOwnSellerService findOwnSellerService, ReserveOfferLineService reserveLineService,
                             CommitOfferOrderService commitOrderService, ReleaseOfferOrderService releaseOrderService,
                             RestockOfferOrderService restockOrderService, FindOfferReservationsService findReservationsService) {
        this.lockForSaleService = lockForSaleService;
        this.findSaleOffersService = findSaleOffersService;
        this.findOwnSellerService = findOwnSellerService;
        this.reserveLineService = reserveLineService;
        this.commitOrderService = commitOrderService;
        this.releaseOrderService = releaseOrderService;
        this.restockOrderService = restockOrderService;
        this.findReservationsService = findReservationsService;
    }

    @Override
    public OfferQuote lockForSale(long companyId, Long offerId) {
        return lockForSaleService.lockForSale(companyId, offerId);
    }

    @Override
    public List<OfferQuote> forSale(long companyId, Long skuId) {
        return findSaleOffersService.forSale(companyId, skuId);
    }

    @Override
    public Optional<SellerRef> ownSeller(long companyId) {
        return findOwnSellerService.ownSeller(companyId);
    }

    @Override
    public void reserveLine(long companyId, Long offerId, Long orderId, Long lineId, int quantity) {
        reserveLineService.reserveLine(companyId, offerId, orderId, lineId, quantity);
    }

    @Override
    public void commitOrder(Long orderId) {
        commitOrderService.commitOrder(orderId);
    }

    @Override
    public void releaseOrder(Long orderId, boolean expired) {
        releaseOrderService.releaseOrder(orderId, expired);
    }

    @Override
    public void restockOrder(Long orderId) {
        restockOrderService.restockOrder(orderId);
    }

    @Override
    public List<Reservation> reservations(Long orderId) {
        return findReservationsService.reservations(orderId);
    }
}
