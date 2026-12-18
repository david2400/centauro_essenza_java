package com.essenza.draco.modules.marketplace.application.service.offer_stock;

import java.time.Clock;

import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;

import com.essenza.draco.modules.marketplace.application.port.OfferSaleStore;
import com.essenza.draco.modules.marketplace.application.port.OfferSaleStore.ReservationRow;
import com.essenza.draco.modules.marketplace.application.port.OfferSaleStore.SaleOffer;
import com.essenza.draco.modules.marketplace.application.service.ConsignmentService;
import com.essenza.draco.modules.marketplace.application.service.SellerProceedsService;
import com.essenza.draco.modules.marketplace.domain.offer.OfferReservation;
import com.essenza.draco.modules.marketplace.domain.offer.OfferReservation.Move;
import com.essenza.draco.modules.marketplace.domain.offer.OfferReservation.Operation;
import com.essenza.draco.shared.common.marketplace.OfferStock.OfferQuote;

/** Lógica compartida del stock de ofertas: movimientos de las reservas y efectos en consignación y abonos. */
@Component
public class OfferStockSupport {

    private final OfferSaleStore store;
    private final Clock clock;
    private final ConsignmentService consignment;
    private final SellerProceedsService proceeds;

    public OfferStockSupport(OfferSaleStore store, Clock marketplaceClock, @Nullable ConsignmentService consignment,
                             @Nullable SellerProceedsService proceeds) {
        this.store = store;
        this.clock = marketplaceClock;
        this.consignment = consignment;
        this.proceeds = proceeds;
    }

    public void apply(Long orderId, Operation operation) {
        if (orderId == null) {
            return;
        }
        for (ReservationRow reservation : store.reservations(orderId, true)) {
            Move move = OfferReservation.move(reservation.status(), operation);
            if (move == null) {
                continue;
            }
            if (move.restoresStock()) {
                store.increment(reservation.companyId(), reservation.offerId(), reservation.quantity(), clock.instant());
            }
            store.setReservationStatus(reservation.id(), move.to(), clock.instant());
            // Ofertas con despacho de la plataforma: pagar descuenta la consignación y cancelar lo pagado la repone.
            if (consignment != null && move.to() == OfferReservation.Status.COMMITTED) {
                consignment.sold(reservation.offerId(), reservation.orderId(), reservation.lineId(), reservation.quantity());
            } else if (consignment != null && move.to() == OfferReservation.Status.RETURNED) {
                consignment.unsold(reservation.offerId(), reservation.orderId(), reservation.lineId());
            }
            // Ofertas que despacha el vendedor: si la tienda cobró, le abona lo pagado (y lo reversa al cancelar).
            if (proceeds != null && move.to() == OfferReservation.Status.COMMITTED) {
                proceeds.sold(reservation.offerId(), reservation.lineId());
            } else if (proceeds != null && move.to() == OfferReservation.Status.RETURNED) {
                proceeds.unsold(reservation.offerId(), reservation.lineId());
            }
        }
    }

    public static OfferQuote quote(SaleOffer offer) {
        return new OfferQuote(offer.id(), offer.seller().id(), offer.seller().name(), offer.skuId(), offer.currency(),
                offer.price(), offer.availableQuantity(), offer.handlingDays(), offer.condition(),
                "PLATFORM".equals(offer.fulfillment()));
    }

    public Clock clock() {
        return clock;
    }
}
