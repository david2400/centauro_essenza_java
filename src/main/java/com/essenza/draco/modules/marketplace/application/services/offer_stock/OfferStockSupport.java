package com.essenza.draco.modules.marketplace.application.services.offer_stock;

import java.time.Clock;

import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;

import com.essenza.draco.modules.marketplace.application.output.repository.OfferSaleStore;
import com.essenza.draco.modules.marketplace.application.output.repository.OfferSaleStore.ReservationRow;
import com.essenza.draco.modules.marketplace.application.output.repository.OfferSaleStore.SaleOffer;
import com.essenza.draco.modules.marketplace.application.input.consignment.RecordConsignmentSaleUseCase;
import com.essenza.draco.modules.marketplace.application.input.consignment.ReverseConsignmentSaleUseCase;
import com.essenza.draco.modules.marketplace.application.input.seller_proceeds.RecordProceedsSaleUseCase;
import com.essenza.draco.modules.marketplace.application.input.seller_proceeds.ReverseProceedsSaleUseCase;
import com.essenza.draco.modules.marketplace.domain.offer.OfferReservation;
import com.essenza.draco.modules.marketplace.domain.offer.OfferReservation.Move;
import com.essenza.draco.modules.marketplace.domain.offer.OfferReservation.Operation;
import com.essenza.draco.shared.common.marketplace.OfferStock.OfferQuote;

/** Lógica compartida del stock de ofertas: movimientos de las reservas y efectos en consignación y abonos. */
@Component
public class OfferStockSupport {

    private final OfferSaleStore store;
    private final Clock clock;
    private final RecordConsignmentSaleUseCase consignmentSales;
    private final ReverseConsignmentSaleUseCase consignmentReversals;
    private final RecordProceedsSaleUseCase proceedsSales;
    private final ReverseProceedsSaleUseCase proceedsReversals;

    public OfferStockSupport(OfferSaleStore store, Clock marketplaceClock,
                             @Nullable RecordConsignmentSaleUseCase consignmentSales,
                             @Nullable ReverseConsignmentSaleUseCase consignmentReversals,
                             @Nullable RecordProceedsSaleUseCase proceedsSales,
                             @Nullable ReverseProceedsSaleUseCase proceedsReversals) {
        this.store = store;
        this.clock = marketplaceClock;
        this.consignmentSales = consignmentSales;
        this.consignmentReversals = consignmentReversals;
        this.proceedsSales = proceedsSales;
        this.proceedsReversals = proceedsReversals;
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
            if (consignmentSales != null && move.to() == OfferReservation.Status.COMMITTED) {
                consignmentSales.sold(reservation.offerId(), reservation.orderId(), reservation.lineId(), reservation.quantity());
            } else if (consignmentReversals != null && move.to() == OfferReservation.Status.RETURNED) {
                consignmentReversals.unsold(reservation.offerId(), reservation.orderId(), reservation.lineId());
            }
            // Ofertas que despacha el vendedor: si la tienda cobró, le abona lo pagado (y lo reversa al cancelar).
            if (proceedsSales != null && move.to() == OfferReservation.Status.COMMITTED) {
                proceedsSales.sold(reservation.offerId(), reservation.lineId());
            } else if (proceedsReversals != null && move.to() == OfferReservation.Status.RETURNED) {
                proceedsReversals.unsold(reservation.offerId(), reservation.lineId());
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
