package com.essenza.draco.modules.marketplace.application.services.commission;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.domain.dto.BillingDtos.BillingSummaryDto;
import com.essenza.draco.modules.marketplace.domain.dto.BillingDtos.StatusTotalDto;
import com.essenza.draco.modules.marketplace.application.input.commission.GetBillingSummaryUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.CommissionStore;
import com.essenza.draco.modules.marketplace.application.output.repository.CommissionStore.Totals;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerLedgerStore;
import com.essenza.draco.modules.marketplace.domain.billing.CommissionRules.Status;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Comisiones por estado y saldo por cobrar a vendedores. */
@Service
public class GetBillingSummaryService implements GetBillingSummaryUseCase {

    private final CommissionStore commissions;
    private final SellerLedgerStore ledger;
    private final ActorProvider actors;

    public GetBillingSummaryService(CommissionStore commissions, SellerLedgerStore ledger, ActorProvider actors) {
        this.commissions = commissions;
        this.ledger = ledger;
        this.actors = actors;
    }

    @Override
    @Transactional(readOnly = true)
    public BillingSummaryDto summary() {
        RequestActor actor = actors.current().require(MarketplacePermissions.BILLING_VIEW);
        Map<String, Totals> totals = commissions.totalsByStatus(actor.companyId(), null);
        List<StatusTotalDto> byStatus = new ArrayList<>();
        for (Status status : Status.values()) {
            Totals t = totals.getOrDefault(status.name(), new Totals(0, BigDecimal.ZERO));
            byStatus.add(new StatusTotalDto(status.name(), t.count(), t.amount()));
        }
        Map<Long, BigDecimal> balances = ledger.balances(actor.companyId());
        BigDecimal receivable = balances.values().stream().filter(b -> b.signum() > 0).reduce(BigDecimal.ZERO, BigDecimal::add);
        long withBalance = balances.values().stream().filter(b -> b.signum() > 0).count();
        return new BillingSummaryDto(byStatus, receivable, withBalance);
    }
}
