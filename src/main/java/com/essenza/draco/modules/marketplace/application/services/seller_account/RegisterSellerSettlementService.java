package com.essenza.draco.modules.marketplace.application.services.seller_account;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.domain.dto.BillingDtos.SellerAccountDto;
import com.essenza.draco.modules.marketplace.domain.dto.BillingDtos.SellerPaymentRequest;
import com.essenza.draco.modules.marketplace.application.input.seller_account.GetSellerStatementUseCase;
import com.essenza.draco.modules.marketplace.application.input.seller_account.RegisterSellerSettlementUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerLedgerStore;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerLedgerStore.NewEntry;
import com.essenza.draco.modules.marketplace.domain.MarketplaceRuleViolation;
import com.essenza.draco.modules.marketplace.domain.plan.Money;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/**
 * Liquidación: la tienda le paga al vendedor lo que le debe (ventas en consignación cobradas
 * por la tienda, menos comisiones y cargos). Solo hasta el saldo a favor del vendedor.
 */
@Service
public class RegisterSellerSettlementService implements RegisterSellerSettlementUseCase {

    private final SellerLedgerStore ledger;
    private final ActorProvider actors;
    private final SellerAccountSupport support;
    private final GetSellerStatementUseCase statement;

    public RegisterSellerSettlementService(SellerLedgerStore ledger, ActorProvider actors, SellerAccountSupport support,
                                           GetSellerStatementUseCase statement) {
        this.ledger = ledger;
        this.actors = actors;
        this.support = support;
        this.statement = statement;
    }

    @Override
    @Transactional
    public SellerAccountDto registerSettlement(long sellerId, SellerPaymentRequest request) {
        RequestActor actor = actors.current().require(MarketplacePermissions.BILLING_MANAGE);
        support.seller(actor, sellerId, true);
        String currency = support.currencyOf(actor, sellerId);
        BigDecimal amount = Money.amount(request.amount(), currency, "El valor de la liquidación");
        MarketplaceRuleViolation.check(amount.signum() > 0, "El valor de la liquidación debe ser mayor que cero.");
        BigDecimal balance = ledger.balances(actor.companyId()).getOrDefault(sellerId, BigDecimal.ZERO);
        BigDecimal payable = balance.signum() < 0 ? balance.negate() : BigDecimal.ZERO;
        MarketplaceRuleViolation.check(amount.compareTo(payable) <= 0, "Al vendedor se le deben "
                + payable.stripTrailingZeros().toPlainString() + " " + currency + ": no se puede liquidar más.");
        LocalDate date = support.dateOf(request.date());
        String reference = SellerAccountSupport.clip(request.reference(), 80);
        MarketplaceRuleViolation.check(reference != null, "Indica la referencia de la liquidación (comprobante o transferencia).");
        boolean posted = ledger.post(actor.companyId(), new NewEntry(sellerId, "SETTLEMENT", amount, currency, date, null,
                BigDecimal.ZERO, reference, null, null, "SET:" + SellerAccountSupport.key(request.key()),
                SellerAccountSupport.clip(request.note(), 500)),
                actor.userId(), actor.displayName(), support.clock().instant());
        if (!posted) {
            throw new ConflictException("Esa liquidación ya estaba registrada.");
        }
        return statement.statement(sellerId, null);
    }
}
