package com.essenza.draco.modules.marketplace.application.services.seller_proceeds;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.essenza.draco.modules.marketplace.application.output.repository.ConsignmentStore;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerLedgerStore;

/**
 * Asientos compartidos de lo que la tienda cobra por cuenta del vendedor externo
 * ({@code essenza.marketplace.collection=STORE}): abono MARKETPLACE_SALE al pagarse y reverso
 * MARKETPLACE_REVERSAL al cancelarse o reembolsarse. Con {@code collection=SELLER} no se abona
 * nada: el comprador le paga al vendedor por fuera.
 */
@Service
public class ProceedsSupport {

    static final String SALE = "MARKETPLACE_SALE";
    static final String REVERSAL = "MARKETPLACE_REVERSAL";
    static final String SYSTEM = "system";

    final ConsignmentStore store;
    final SellerLedgerStore ledger;
    final Clock clock;
    final boolean storeCollects;

    @Autowired
    public ProceedsSupport(ConsignmentStore store, SellerLedgerStore ledger, Clock marketplaceClock,
                           @Value("${essenza.marketplace.collection:STORE}") String collection) {
        this(store, ledger, marketplaceClock, !"SELLER".equalsIgnoreCase(collection == null ? "" : collection.trim()), true);
    }

    /** Constructor crudo para las pruebas de integración. */
    public ProceedsSupport(ConsignmentStore store, SellerLedgerStore ledger, Clock marketplaceClock, boolean storeCollects,
                           boolean parsed) {
        this.store = store;
        this.ledger = ledger;
        this.clock = marketplaceClock;
        this.storeCollects = storeCollects;
    }

    static String saleKey(long lineId) {
        return "MP-SALE:" + lineId;
    }

    ConsignmentStore.OfferRef sellerOffer(long offerId) {
        ConsignmentStore.OfferRef offer = store.offer(offerId).orElse(null);
        return offer == null || "PLATFORM".equals(offer.fulfillment()) ? null : offer;
    }

    static String reference(ConsignmentStore.LineSale sale) {
        return sale.orderNumber() != null ? sale.orderNumber() : "#" + sale.orderId();
    }

    boolean post(long companyId, long sellerId, String type, BigDecimal amount, String reference, String key, String note,
                 String actorId, String actorName) {
        if (amount == null || amount.signum() == 0) {
            return false;
        }
        Instant now = clock.instant();
        LocalDate today = LocalDate.ofInstant(now, clock.getZone());
        return ledger.post(companyId, new SellerLedgerStore.NewEntry(sellerId, type, amount, "COP", today, null, BigDecimal.ZERO,
                reference, null, null, key, note), actorId, actorName, now);
    }
}
