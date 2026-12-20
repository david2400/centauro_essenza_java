package com.essenza.draco.modules.marketplace.application.services.seller_account;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.domain.dto.BillingDtos.LedgerEntryDto;
import com.essenza.draco.modules.marketplace.domain.dto.BillingDtos.SellerAccountDto;
import com.essenza.draco.modules.marketplace.application.input.seller_account.GetSellerStatementUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.CommissionStore;
import com.essenza.draco.modules.marketplace.application.output.repository.CommissionStore.Totals;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerLedgerStore;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerLedgerStore.LedgerRow;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerStore.SellerRow;
import com.essenza.draco.modules.marketplace.domain.billing.SellerStatement;
import com.essenza.draco.modules.marketplace.domain.billing.SellerStatement.OpenCharge;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

import java.time.Clock;

/** Estado de cuenta del vendedor con la plataforma: cargos, abonos, saldo, vencido e interés de mora. */
@Service
public class GetSellerStatementService implements GetSellerStatementUseCase {

    private final SellerLedgerStore ledger;
    private final CommissionStore commissions;
    private final ActorProvider actors;
    private final Clock clock;
    private final SellerAccountSupport support;

    public GetSellerStatementService(SellerLedgerStore ledger, CommissionStore commissions, ActorProvider actors,
                                     Clock marketplaceClock, SellerAccountSupport support) {
        this.ledger = ledger;
        this.commissions = commissions;
        this.actors = actors;
        this.clock = marketplaceClock;
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public SellerAccountDto statement(long sellerId, LocalDate asOf) {
        RequestActor actor = actors.current().require(MarketplacePermissions.BILLING_VIEW);
        SellerRow seller = support.seller(actor, sellerId, false);
        LocalDate date = asOf == null ? LocalDate.now(clock) : asOf;
        List<LedgerRow> rows = ledger.entries(actor.companyId(), sellerId);
        String currency = rows.isEmpty() ? "COP" : rows.get(0).currency();
        SellerStatement.Result result = SellerStatement.of(currency, rows.stream()
                .map(r -> new SellerStatement.Entry(r.id(), r.amount(), r.entryDate(), r.dueOn(), r.interestMonthlyPct()))
                .toList(), date);
        Map<Long, OpenCharge> open = new HashMap<>();
        result.open().forEach(charge -> open.put(charge.entryId(), charge));
        Totals pending = commissions.totalsByStatus(actor.companyId(), sellerId).getOrDefault("PENDING",
                new Totals(0, BigDecimal.ZERO));
        List<LedgerEntryDto> entries = new ArrayList<>();
        for (int i = rows.size() - 1; i >= 0; i--) {
            LedgerRow r = rows.get(i);
            OpenCharge charge = open.get(r.id());
            entries.add(new LedgerEntryDto(r.id(), r.type(), r.amount(), r.currency(), r.entryDate(), r.dueOn(),
                    charge == null ? BigDecimal.ZERO : charge.open(), charge == null ? 0 : charge.daysOverdue(), r.reference(),
                    r.commissionId(), r.feeCycle(), r.note(), r.createdByName(), r.createdAt()));
        }
        return new SellerAccountDto(seller.id(), seller.profile().tradeName() != null ? seller.profile().tradeName() : seller.profile().legalName(),
                currency, date, result.charges(), result.credits(), result.balance(), result.overdue(), result.lateInterest(),
                result.unappliedCredit(), pending.amount(), entries);
    }
}
