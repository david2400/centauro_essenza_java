package com.essenza.draco.modules.marketplace.application.services.commission;

import com.essenza.draco.modules.marketplace.application.input.commission.RecordSaleChangeUseCase;
import java.time.Clock;
import java.time.Instant;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.output.repository.CommissionStore;
import com.essenza.draco.modules.marketplace.application.output.repository.CommissionStore.CommissionRow;
import com.essenza.draco.modules.marketplace.application.output.repository.CommissionStore.SellerRef;
import com.essenza.draco.shared.common.marketplace.SellerCommissions.SaleChange;

/** Registra el efecto de cada cambio de estado de una venta de vendedor externo (dentro de la transacción de ventas). */
@Service
@Transactional
public class RecordSaleChangeService implements RecordSaleChangeUseCase {

    private final CommissionStore commissions;
    private final Clock clock;
    private final CommissionSupport support;

    public RecordSaleChangeService(CommissionStore commissions, Clock marketplaceClock, CommissionSupport support) {
        this.commissions = commissions;
        this.clock = marketplaceClock;
        this.support = support;
    }

    public void orderChanged(SaleChange change) {
        if (change == null || change.orderId() == null || change.sellerId() == null || change.status() == null) {
            return;
        }
        Optional<SellerRef> seller = commissions.seller(change.sellerId());
        if (seller.isEmpty() || !"EXTERNAL".equals(seller.get().kind())) {
            return;
        }
        Instant at = change.at() == null ? clock.instant() : change.at();
        switch (change.status()) {
            case "PAID" -> {
                if (commissions.byOrder(change.orderId(), true).isEmpty()) {
                    support.create(seller.get(), change, at);
                }
            }
            case "DELIVERED" -> commissions.byOrder(change.orderId(), true).ifPresent(c -> support.delivered(c, at));
            case "CANCELLED" -> commissions.byOrder(change.orderId(), true).ifPresent(c -> support.cancelled(c, at));
            default -> {
            }
        }
    }
}
