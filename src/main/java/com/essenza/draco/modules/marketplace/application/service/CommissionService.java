package com.essenza.draco.modules.marketplace.application.service;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.essenza.draco.modules.marketplace.application.dto.BillingDtos.AccrualRunDto;
import com.essenza.draco.modules.marketplace.application.dto.BillingDtos.BillingSummaryDto;
import com.essenza.draco.modules.marketplace.application.dto.BillingDtos.CommissionDto;
import com.essenza.draco.modules.marketplace.application.port.AssignmentStore;
import com.essenza.draco.modules.marketplace.application.port.CommissionStore;
import com.essenza.draco.modules.marketplace.application.port.CommissionStore.CommissionFilter;
import com.essenza.draco.modules.marketplace.application.port.SellerLedgerStore;
import com.essenza.draco.modules.marketplace.application.service.commission.AccrueCommissionService;
import com.essenza.draco.modules.marketplace.application.service.commission.AccrueDueCommissionsService;
import com.essenza.draco.modules.marketplace.application.service.commission.CommissionSupport;
import com.essenza.draco.modules.marketplace.application.service.commission.FindDueCommissionsService;
import com.essenza.draco.modules.marketplace.application.service.commission.GetBillingSummaryService;
import com.essenza.draco.modules.marketplace.application.service.commission.RecalculateCommissionService;
import com.essenza.draco.modules.marketplace.application.service.commission.RecordCommissionRefundService;
import com.essenza.draco.modules.marketplace.application.service.commission.RecordSaleChangeService;
import com.essenza.draco.modules.marketplace.application.service.commission.SearchCommissionsService;
import com.essenza.draco.shared.common.marketplace.SellerCommissions;
import com.essenza.draco.shared.security.ActorProvider;

/**
 * Fachada de las comisiones de marketplace: implementa el SPI compartido {@link SellerCommissions}
 * (lo consume ventas) y delega cada operación en su servicio especializado. El constructor crudo
 * compone los servicios internamente para las pruebas de integración; en producción Spring inyecta
 * los servicios por operación, que llevan las anotaciones transaccionales.
 */
@Service
public class CommissionService implements SellerCommissions {

    private final RecordSaleChangeService saleChanges;
    private final RecordCommissionRefundService refunds;
    private final FindDueCommissionsService dueCommissions;
    private final AccrueCommissionService accrual;
    private final AccrueDueCommissionsService accrueDue;
    private final RecalculateCommissionService recalculator;
    private final SearchCommissionsService searcher;
    private final GetBillingSummaryService summarizer;

    @Autowired
    public CommissionService(RecordSaleChangeService saleChanges, RecordCommissionRefundService refunds,
                             FindDueCommissionsService dueCommissions, AccrueCommissionService accrual,
                             AccrueDueCommissionsService accrueDue, RecalculateCommissionService recalculator,
                             SearchCommissionsService searcher, GetBillingSummaryService summarizer) {
        this.saleChanges = saleChanges;
        this.refunds = refunds;
        this.dueCommissions = dueCommissions;
        this.accrual = accrual;
        this.accrueDue = accrueDue;
        this.recalculator = recalculator;
        this.searcher = searcher;
        this.summarizer = summarizer;
    }

    /** Constructor crudo para las pruebas de integración: compone los servicios sin transacciones. */
    public CommissionService(CommissionStore commissions, SellerLedgerStore ledger, AssignmentStore assignments,
                             ActorProvider actors, Clock marketplaceClock) {
        CommissionSupport support = new CommissionSupport(commissions, ledger, assignments, marketplaceClock);
        this.saleChanges = new RecordSaleChangeService(commissions, marketplaceClock, support);
        this.refunds = new RecordCommissionRefundService(commissions, assignments, support);
        this.dueCommissions = new FindDueCommissionsService(commissions, marketplaceClock);
        this.accrual = new AccrueCommissionService(commissions, marketplaceClock, support);
        this.accrueDue = new AccrueDueCommissionsService(commissions, actors, marketplaceClock, this.accrual);
        this.recalculator = new RecalculateCommissionService(commissions, assignments, actors, marketplaceClock, support);
        this.searcher = new SearchCommissionsService(commissions, actors);
        this.summarizer = new GetBillingSummaryService(commissions, ledger, actors);
    }

    @Override
    public void orderChanged(SaleChange change) {
        saleChanges.orderChanged(change);
    }

    public void refunded(Long devolutionId, Long orderId, BigDecimal refunded) {
        refunds.refunded(devolutionId, orderId, refunded);
    }

    public void refundedAfterCommit(Long devolutionId, Long orderId, BigDecimal refunded) {
        refunds.refundedAfterCommit(devolutionId, orderId, refunded);
    }

    public List<Long> dueIds() {
        return dueCommissions.dueIds();
    }

    public boolean accrueOne(long commissionId) {
        return accrual.accrueOne(commissionId);
    }

    public AccrualRunDto accrueDueNow() {
        return accrueDue.accrueDueNow();
    }

    public CommissionDto recalculate(long commissionId) {
        return recalculator.recalculate(commissionId);
    }

    public Page<CommissionDto> search(CommissionFilter filter, Pageable pageable) {
        return searcher.search(filter, pageable);
    }

    public BillingSummaryDto summary() {
        return summarizer.summary();
    }
}
