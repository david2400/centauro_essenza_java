package com.essenza.draco.modules.sales.application.services.order;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.input.order.ExpireOrderReservationsUseCase;
import com.essenza.draco.modules.sales.application.output.repository.OrderLedger;
import com.essenza.draco.modules.sales.application.output.repository.OrderLedger.OrderHeader;
import com.essenza.draco.modules.sales.domain.model.OrderStatus;
import com.essenza.draco.modules.sales.domain.model.order.OrderEventType;
import com.essenza.draco.shared.common.inventory.StockReservations;
import com.essenza.draco.shared.common.marketplace.OfferStock;

/** Vence las reservas de órdenes no pagadas a tiempo: libera el stock y las cancela. */
@Service
@Transactional
public class ExpireOrderReservationsService implements ExpireOrderReservationsUseCase {

    private final OrderCrudSupport support;
    private final OrderLedger ledger;
    private final StockReservations reservations;
    private final OfferStock offers;
    private final Duration reservationTtl;

    public ExpireOrderReservationsService(OrderCrudSupport support, OrderLedger ledger, StockReservations reservations,
                                          OfferStock offers,
                                          @Value("${essenza.orders.reservation-ttl:PT24H}") Duration reservationTtl) {
        this.support = support;
        this.ledger = ledger;
        this.reservations = reservations;
        this.offers = offers;
        this.reservationTtl = reservationTtl;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Long> findExpired() {
        return ledger.expiredPendingOrders(Instant.now().minus(reservationTtl));
    }

    @Override
    public boolean cancelExpired(Long orderId) {
        Optional<OrderHeader> header = ledger.lockOrder(orderId);
        if (header.isEmpty() || !header.get().stockManaged()
                || OrderStatus.tryParse(header.get().state()).orElse(null) != OrderStatus.PENDING) {
            return false;
        }
        reservations.releaseOrder(orderId, true);
        offers.releaseOrder(orderId, true);
        ledger.setState(orderId, OrderStatus.CANCELLED.name(), OrderCrudSupport.EXPIRED_REASON);
        support.soporte.log(orderId, OrderEventType.STATUS, OrderStatus.PENDING.name(), OrderStatus.CANCELLED.name(),
                OrderCrudSupport.EXPIRED_REASON, null);
        return true;
    }
}
