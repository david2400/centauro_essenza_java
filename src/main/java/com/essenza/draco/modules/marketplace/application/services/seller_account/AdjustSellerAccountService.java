package com.essenza.draco.modules.marketplace.application.services.seller_account;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.domain.dto.BillingDtos.AdjustmentRequest;
import com.essenza.draco.modules.marketplace.domain.dto.BillingDtos.SellerAccountDto;
import com.essenza.draco.modules.marketplace.application.input.seller_account.AdjustSellerAccountUseCase;
import com.essenza.draco.modules.marketplace.application.input.seller_account.GetSellerStatementUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerLedgerStore;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerLedgerStore.NewEntry;
import com.essenza.draco.modules.marketplace.domain.MarketplaceRuleViolation;
import com.essenza.draco.modules.marketplace.domain.plan.Money;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Ajuste manual con motivo: positivo suma a la deuda, negativo la reduce. */
@Service
public class AdjustSellerAccountService implements AdjustSellerAccountUseCase {

    private final SellerLedgerStore ledger;
    private final ActorProvider actors;
    private final SellerAccountSupport support;
    private final GetSellerStatementUseCase statement;

    public AdjustSellerAccountService(SellerLedgerStore ledger, ActorProvider actors, SellerAccountSupport support,
                                      GetSellerStatementUseCase statement) {
        this.ledger = ledger;
        this.actors = actors;
        this.support = support;
        this.statement = statement;
    }

    @Override
    @Transactional
    public SellerAccountDto adjust(long sellerId, AdjustmentRequest request) {
        RequestActor actor = actors.current().require(MarketplacePermissions.BILLING_ADJUST);
        support.seller(actor, sellerId, true);
        String currency = support.currencyOf(actor, sellerId);
        MarketplaceRuleViolation.check(request.amount() != null && request.amount().signum() != 0,
                "El ajuste debe ser distinto de cero.");
        BigDecimal amount = Money.amount(request.amount().abs(), currency, "El valor del ajuste");
        MarketplaceRuleViolation.check(amount.compareTo(SellerAccountSupport.MAX_AMOUNT) < 0, "El valor del ajuste es demasiado alto.");
        String reason = SellerAccountSupport.clip(request.reason(), 500);
        MarketplaceRuleViolation.check(reason != null && reason.length() >= 5, "Explica el motivo del ajuste (mínimo 5 caracteres).");
        LocalDate date = support.dateOf(request.date());
        BigDecimal signed = request.amount().signum() < 0 ? amount.negate() : amount;
        if (!ledger.post(actor.companyId(), new NewEntry(sellerId, "ADJUSTMENT", signed, currency, date,
                signed.signum() > 0 ? date : null, BigDecimal.ZERO, null, null, null,
                "ADJ:" + SellerAccountSupport.key(request.key()), reason),
                actor.userId(), actor.displayName(), support.clock().instant())) {
            throw new ConflictException("Ese ajuste ya estaba registrado.");
        }
        return statement.statement(sellerId, null);
    }
}
