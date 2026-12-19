package com.essenza.draco.modules.marketplace.application.service;

import java.math.BigDecimal;
import java.time.Clock;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.essenza.draco.modules.marketplace.application.port.ConsignmentStore;
import com.essenza.draco.modules.marketplace.application.port.SellerLedgerStore;
import com.essenza.draco.modules.marketplace.application.service.seller_proceeds.ProceedsSupport;
import com.essenza.draco.modules.marketplace.application.service.seller_proceeds.RecordProceedsSaleService;
import com.essenza.draco.modules.marketplace.application.service.seller_proceeds.RefundProceedsService;
import com.essenza.draco.modules.marketplace.application.service.seller_proceeds.ReverseProceedsSaleService;

/**
 * Fachada de los abonos al vendedor por lo cobrado en su nombre: delega cada operación en su
 * servicio especializado (que lleva la propagación REQUIRED para unirse a la transacción del pago).
 * El constructor crudo compone los servicios internamente para las pruebas de integración.
 */
@Service
public class SellerProceedsService {

    private final RecordProceedsSaleService sales;
    private final ReverseProceedsSaleService reversals;
    private final RefundProceedsService refunds;

    @Autowired
    public SellerProceedsService(RecordProceedsSaleService sales, ReverseProceedsSaleService reversals,
                                 RefundProceedsService refunds) {
        this.sales = sales;
        this.reversals = reversals;
        this.refunds = refunds;
    }

    /** Constructor crudo para las pruebas de integración: compone los servicios sin transacciones. */
    public SellerProceedsService(ConsignmentStore store, SellerLedgerStore ledger, Clock marketplaceClock,
                                 @Value("${essenza.marketplace.collection:STORE}") String collection) {
        ProceedsSupport support = new ProceedsSupport(store, ledger, marketplaceClock,
                !"SELLER".equalsIgnoreCase(collection == null ? "" : collection.trim()), true);
        this.sales = new RecordProceedsSaleService(support);
        this.reversals = new ReverseProceedsSaleService(support);
        this.refunds = new RefundProceedsService(support);
    }

    public void sold(long offerId, long lineId) {
        sales.sold(offerId, lineId);
    }

    public void unsold(long offerId, long lineId) {
        reversals.unsold(offerId, lineId);
    }

    public BigDecimal refund(long companyId, long sellerId, long orderId, String reference, String idempotencyKey, BigDecimal amount,
                             String note, String actorId, String actorName) {
        return refunds.refund(companyId, sellerId, orderId, reference, idempotencyKey, amount, note, actorId, actorName);
    }
}
